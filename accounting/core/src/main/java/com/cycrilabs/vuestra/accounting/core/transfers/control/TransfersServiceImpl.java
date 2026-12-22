package com.cycrilabs.vuestra.accounting.core.transfers.control;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.boundary.TransfersService;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferStatus;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.transactions.boundary.TransactionsRepository;
import com.cycrilabs.vuestra.accounting.core.transactions.control.TransactionMapper;
import com.cycrilabs.vuestra.accounting.core.transactions.control.TransactionNormalizer;
import com.cycrilabs.vuestra.accounting.core.transactions.control.TransactionValidator;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transfers.boundary.TransfersRepository;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class TransfersServiceImpl implements TransfersService {
    private final TransfersRepository repository;
    private final TransferMapper mapper;
    private final TransfersConfig config;
    private final TransactionsRepository transactionsRepository;
    private final TransactionMapper transactionMapper;
    private final TransactionNormalizer transactionNormalizer;
    private final TransactionValidator transactionValidator;
    private final AccountsRepository accountsRepository;
    private final AccountBalanceSync balanceSync;

    @Override
    public TransferDTO create(final TransferTransactionDTO payload) throws DataNotFoundException {
        final Account from = accountsRepository.findById(payload.getFromAccountId());
        final Account to = accountsRepository.findById(payload.getToAccountId());

        // the money leaves the source account (outflow) and enters the target account (inflow)
        final Transaction outflow = createTransaction(payload, payload.getAmount().abs().negate());
        final Transaction inflow = createTransaction(payload, resolveToAmount(payload, from, to));
        transactionsRepository.persist(from.getId(), outflow);
        transactionsRepository.persist(to.getId(), inflow);
        final Transfer transfer =
                createTransfer(outflow, inflow, TransferStatus.CONFIRMED, payload.getNotes());
        // lock the accounts in a fixed order to avoid deadlocks between opposite transfers
        if (from.getId().compareTo(to.getId()) < 0) {
            balanceSync.recalculate(from.getId(), outflow.getDate());
            balanceSync.recalculate(to.getId(), inflow.getDate());
        } else {
            balanceSync.recalculate(to.getId(), inflow.getDate());
            balanceSync.recalculate(from.getId(), outflow.getDate());
        }

        return mapper.toDTO(transfer);
    }

    /**
     * Returns the positive amount added to the target account.
     */
    private static BigDecimal resolveToAmount(final TransferTransactionDTO payload,
            final Account from, final Account to) {
        if (from.getCurrency().equals(to.getCurrency())) {
            if (payload.getToAmount() != null
                    && payload.getToAmount().abs().compareTo(payload.getAmount().abs()) != 0) {
                throw new InvalidTransferException(
                        "The amounts of a transfer in the same currency must match");
            }
            return payload.getAmount().abs();
        }
        if (payload.getToAmount() == null) {
            throw new InvalidTransferException(
                    "The amount in the currency of the target account is required");
        }
        return payload.getToAmount().abs();
    }

    private Transaction createTransaction(final TransferTransactionDTO payload,
            final BigDecimal amount) throws DataNotFoundException {
        final CreateTransactionDTO transaction = transactionMapper.convertDTO(payload);
        transaction.setAmount(amount);
        transaction.setStatus(TransactionStatus.FINAL);
        transactionNormalizer.normalize(transaction);
        transactionValidator.validate(transaction);
        return transactionMapper.fromDTO(transaction);
    }

    @Override
    public TransferDTO link(final LinkTransferDTO payload) throws DataNotFoundException {
        final Transaction outflow =
                transactionsRepository.findById(payload.getOutflowTransactionId());
        final Transaction inflow =
                transactionsRepository.findById(payload.getInflowTransactionId());

        final Transfer transfer =
                createTransfer(outflow, inflow, TransferStatus.CONFIRMED, payload.getNotes());
        repository.deleteRejection(outflow.getId(), inflow.getId());
        return mapper.toDTO(transfer);
    }

    @Override
    public void confirm(final UUID id, final ConfirmTransferDTO payload)
            throws DataNotFoundException {
        final Transfer transfer = repository.findById(id);
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new InvalidTransferException("Only pending transfers can be confirmed");
        }
        transfer.setStatus(TransferStatus.CONFIRMED);
        if (payload != null && payload.getNotes() != null) {
            transfer.setNotes(payload.getNotes());
        }
    }

    @Override
    public void reject(final UUID id) throws DataNotFoundException {
        final Transfer transfer = repository.findById(id);
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new InvalidTransferException("Only pending transfers can be rejected");
        }
        repository.persistRejection(transfer);
        transfer.getOutflowTransaction().setKind(TransactionKind.STANDARD);
        transfer.getInflowTransaction().setKind(TransactionKind.STANDARD);
        repository.remove(transfer);
    }

    @Override
    public ListDTO<TransferDTO> match(final MatchTransfersDTO payload,
            final AccessContext context) {
        final List<TransferMatcher.Match> matches = TransferMatcher.match(
                repository.findMatchCandidates(
                        accountsRepository.findAccessibleIds(context, Permission.WRITE),
                        payload == null ? null : payload.getSince()),
                repository.findRejectedPairs(),
                config.maxDateDifferenceDays());
        final List<TransferDTO> transfers = matches.stream()
                .map(match -> createTransfer(match.outflow(), match.inflow(),
                        TransferStatus.PENDING, null))
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(transfers, Long.valueOf(transfers.size()));
    }

    @Override
    public ListDTO<TransferDTO> read(final TransfersFilterDTO filter,
            final AccessContext context) {
        final Set<UUID> readable =
                accountsRepository.findAccessibleIds(context, Permission.READ);
        final List<TransferDTO> data = repository.findByFilter(filter, readable)
                .stream()
                .map(mapper::toDTO)
                .map(transfer -> withoutHiddenAccounts(transfer, readable))
                .toList();
        return new ListDTO<>(data, repository.countByFilter(filter, readable));
    }

    @Override
    public TransferDTO read(final UUID id, final AccessContext context)
            throws DataNotFoundException {
        final TransferDTO transfer = withoutHiddenAccounts(
                mapper.toDTO(repository.findById(id)),
                accountsRepository.findAccessibleIds(context, Permission.READ));
        if (transfer.getOutflowTransaction() == null && transfer.getInflowTransaction() == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("Transfer \"{0}\" not found.", id));
        }
        return transfer;
    }

    /**
     * Removes the transactions of accounts that are not readable from the transfer.
     */
    static TransferDTO withoutHiddenAccounts(final TransferDTO transfer,
            final Set<UUID> readable) {
        if (!readable.contains(transfer.getOutflowTransaction().getAccountId())) {
            transfer.setOutflowTransaction(null);
        }
        if (!readable.contains(transfer.getInflowTransaction().getAccountId())) {
            transfer.setInflowTransaction(null);
        }
        return transfer;
    }

    /**
     * Validates and links the two transactions. The outflow gets the kind derived from the
     * destination account; the inflow is always a funds movement.
     */
    private Transfer createTransfer(final Transaction outflow, final Transaction inflow,
            final TransferStatus status, final String notes) {
        TransferValidator.validate(outflow, inflow, config.maxDateDifferenceDays());
        if (repository.isLinked(outflow) || repository.isLinked(inflow)) {
            throw new InvalidTransferException("A transaction is already part of a transfer");
        }

        outflow.setKind(
                TransferKindResolver.resolveOutflowKind(inflow.getAccount().getType()));
        inflow.setKind(TransactionKind.FUNDS_MOVEMENT);

        final Transfer transfer = new Transfer();
        transfer.setOutflowTransaction(outflow);
        transfer.setInflowTransaction(inflow);
        transfer.setStatus(status);
        transfer.setNotes(notes);
        repository.persist(transfer);
        return transfer;
    }
}
