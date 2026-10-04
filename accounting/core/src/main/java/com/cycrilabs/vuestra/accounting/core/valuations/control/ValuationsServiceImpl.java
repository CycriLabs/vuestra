package com.cycrilabs.vuestra.accounting.core.valuations.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.valuations.boundary.ValuationsService;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.InvalidValuationException;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationKind;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.boundary.BalancesRepository;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.accounting.core.tags.control.EntryTagsServiceImpl;
import com.cycrilabs.vuestra.accounting.core.valuations.boundary.ValuationsRepository;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ValuationsServiceImpl implements ValuationsService {
    private final ValuationsRepository repository;
    private final ValuationMapper mapper;
    private final AccountsRepository accountsRepository;
    private final BalancesRepository balancesRepository;
    private final AccountBalanceSync balanceSync;
    private final EntryTagsServiceImpl entryTags;

    @Override
    public ValuationDTO create(final UUID accountId, final CreateValuationDTO payload)
            throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final Valuation valuation = persist(account, ValuationKind.CURRENT_ANCHOR,
                payload.getDate(), payload.getAmount(),
                payload.getName() == null ? "Valuation" : payload.getName(), payload.getNotes());
        entryTags.addAll(valuation, payload.getTagIds());
        balanceSync.recalculate(accountId, valuation.getDate());
        return mapper.toDTO(valuation);
    }

    @Override
    public ListDTO<ValuationDTO> read(final UUID accountId) throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final List<ValuationDTO> data = repository.findByAccount(account.getId())
                .stream()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public ValuationDTO readOne(final UUID id) throws DataNotFoundException {
        return mapper.toDTO(repository.findById(id));
    }

    @Override
    public void update(final UUID id, final UpdateValuationDTO payload)
            throws DataNotFoundException {
        final Valuation valuation = repository.findById(id);
        final LocalDate previousDate = valuation.getDate();
        if (payload.getDate() != null) {
            valuation.setDate(payload.getDate());
        }
        if (payload.getAmount() != null) {
            valuation.setAmount(payload.getAmount());
        }
        if (payload.getName() != null) {
            valuation.setName(payload.getName());
        }
        if (payload.getNotes() != null) {
            valuation.setNotes(payload.getNotes());
        }
        balanceSync.recalculate(valuation.getAccountId(),
                previousDate.isBefore(valuation.getDate()) ? previousDate : valuation.getDate());
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Valuation valuation = repository.findById(id);
        if (valuation.getKind() == ValuationKind.OPENING_ANCHOR) {
            throw new InvalidValuationException(
                    "The opening balance of an account cannot be deleted; update it instead");
        }
        entryTags.removeAll(valuation);
        repository.remove(valuation);
        balanceSync.recalculate(valuation.getAccountId(), valuation.getDate());
    }

    @Override
    public ReconciliationDTO previewReconciliation(final UUID accountId,
            final ReconcileAccountDTO payload) throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final BigDecimal calculated =
                balancesRepository.findLatestOnOrBefore(account.getId(), payload.getDate())
                        .map(Balance::getBalance)
                        .orElse(BigDecimal.ZERO);

        final ReconciliationDTO reconciliation = new ReconciliationDTO();
        reconciliation.setDate(payload.getDate());
        reconciliation.setCalculatedBalance(calculated);
        reconciliation.setActualBalance(payload.getBalance());
        reconciliation.setDifference(payload.getBalance().subtract(calculated));
        return reconciliation;
    }

    @Override
    public ReconciliationDTO reconcile(final UUID accountId, final ReconcileAccountDTO payload)
            throws DataNotFoundException {
        final ReconciliationDTO reconciliation = previewReconciliation(accountId, payload);
        final Account account = accountsRepository.findById(accountId);
        persist(account, ValuationKind.RECONCILIATION, payload.getDate(), payload.getBalance(),
                "Reconciliation", payload.getNotes());
        balanceSync.recalculate(accountId, payload.getDate());
        return reconciliation;
    }

    private Valuation persist(final Account account, final ValuationKind kind,
            final LocalDate date, final BigDecimal amount, final String name,
            final String notes) {
        final Valuation valuation = new Valuation();
        valuation.setKind(kind);
        valuation.setAccount(account);
        valuation.setDate(date);
        valuation.setAmount(amount);
        valuation.setCurrency(account.getCurrency());
        valuation.setName(name);
        valuation.setNotes(notes);
        valuation.setStatus(TransactionStatus.FINAL);
        repository.persist(valuation);
        return valuation;
    }
}
