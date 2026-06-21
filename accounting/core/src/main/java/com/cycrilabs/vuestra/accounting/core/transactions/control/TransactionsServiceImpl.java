package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.transactions.boundary.TransactionsRepository;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class TransactionsServiceImpl implements TransactionsService {
    private final TransactionMapper mapper;
    private final TransactionItemMapper transactionItemMapper;
    private final TransactionNormalizer normalizer;
    private final TransactionValidator validator;
    private final TransactionStatusTransitionValidator transitionValidator;
    private final TransactionsRepository repository;
    private final AccountsRepository accountsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public TransactionDTO create(final UUID accountId, final CreateTransactionDTO payload)
            throws DataNotFoundException, InvalidTransactionException {
        normalizer.normalize(payload);
        validator.validate(payload);
        final Transaction entity = mapper.fromDTO(payload);
        repository.persist(accountId, entity);

        return mapper.toDTO(entity);
    }

    @Override
    public void createBulk(final UUID accountId, final List<CreateTransactionDTO> payload) {
        payload.forEach(normalizer::normalize);
        // TODO: collect errors and return all at once
        try {
            for (final CreateTransactionDTO createTransaction : payload) {
                validator.validate(createTransaction);
            }
        } catch (final InvalidTransactionException | DataNotFoundException e) {
            // must be handled
        }
        final List<Transaction> entities = payload.stream()
                .map(mapper::fromDTO)
                .toList();
        repository.persistBulk(accountId, entities);
    }

    @Override
    public TransactionDTO read(final UUID id) throws DataNotFoundException {
        return mapper.toDTO(repository.findById(id));
    }

    @Override
    public ListDTO<TransactionDTO> read(final TransactionsFilterDTO filterParams) {
        final List<TransactionDTO> data = repository.findByFilter(filterParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long dataCount = repository.countByFilter(filterParams);
        return new ListDTO<>(data, dataCount);
    }

    @Override
    public ListDTO<TransactionDTO> read(final UUID accountId,
            final TransactionsFilterDTO filterParams) {
        final List<TransactionDTO> data = repository.findByFilter(accountId, filterParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long dataCount = repository.countByFilter(accountId, filterParams);
        return new ListDTO<>(data, dataCount);
    }

    @Override
    public void transfer(final TransferTransactionDTO transferTransaction)
            throws DataNotFoundException {
        // TODO: collect errors and return all at once
        final CreateTransactionDTO fromTransaction = mapper.convertDTO(transferTransaction);
        fromTransaction.setType(TransactionType.TRANSFER);
        normalizer.normalize(fromTransaction);
        validator.validate(fromTransaction);
        final CreateTransactionDTO toTransaction = mapper.convertDTO(transferTransaction);
        toTransaction.setType(TransactionType.TRANSFER);
        normalizer.normalize(toTransaction);
        validator.validate(toTransaction);

        repository.transfer(transferTransaction.getFromAccountId(), mapper.fromDTO(fromTransaction),
                transferTransaction.getToAccountId(), mapper.fromDTO(toTransaction));
    }

    @Override
    public void update(final UUID id, final UpdateTransactionDTO payload)
            throws DataNotFoundException {
        final Transaction transaction = repository.findById(id);
        validator.validate(payload, transaction);
        mapper.patchDTO(payload, transaction);

        if (payload.getItems() != null) {
            updateTransactionItems(transaction, payload.getItems());

            TransactionValidator.validateBalance(transaction, true);

            repository.merge(transaction);
        }
    }

    private void updateTransactionItems(final Transaction transaction,
            final List<UpdateTransactionItemDTO> items) {
        if (items.isEmpty()) {
            // If the items are empty, we need to derive an item from the transaction
            final TransactionItem item = new TransactionItem();
            item.setAmount(transaction.getAmount());
            item.setDescription(transaction.getDescription());
            item.setCategory(transaction.getCategory());

            transaction.getItems().clear();
            transaction.getItems().add(item);
            return;
        }

        // Add new items and update existing ones
        final Map<UUID, TransactionItem> existingItemMap = transaction.getItems()
                .stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        for (final UpdateTransactionItemDTO item : items) {
            if (item.getId() == null) {
                final TransactionItem transactionItem = transactionItemMapper.fromDTO(item);
                transaction.getItems().add(transactionItem);
            } else {
                final TransactionItem existingItem = existingItemMap.remove(item.getId());
                transactionItemMapper.patchDTO(item, existingItem);
            }
        }

        // Remove items that were not updated
        for (final TransactionItem item : existingItemMap.values()) {
            transaction.getItems().remove(item);
        }
    }

    @Override
    public void apply(final UUID id) throws DataNotFoundException {
        final Transaction transaction = repository.findById(id);
        transitionValidator.validateTransition(transaction, TransactionStatus.FINAL);

        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        final Account account = accountsRepository.findById(transaction.getAccountId());
        transaction.setStatus(TransactionStatus.FINAL);
        repository.persistBalanceEntry(transaction, account);
    }
}
