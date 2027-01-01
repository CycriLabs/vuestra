package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.reporting.control.ReportingConfig;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEngine;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator;
import com.cycrilabs.vuestra.accounting.core.transactions.boundary.TransactionsRepository;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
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
    private final AccountBalanceSync balanceSync;
    private final RuleEngine ruleEngine;
    private final ExchangeRatesRepository exchangeRatesRepository;
    private final ReportingConfig reportingConfig;

    @Override
    public TransactionDTO create(final UUID accountId, final CreateTransactionDTO payload)
            throws DataNotFoundException, InvalidTransactionException {
        normalizer.normalize(payload);
        validator.validate(payload);
        final Transaction entity = mapper.fromDTO(payload);
        final List<RuleEngine.Applied> applied = ruleEngine.applyActiveRules(entity, accountId);
        repository.persist(accountId, entity);
        ruleEngine.record(entity, applied);
        if (entity.getStatus() == TransactionStatus.FINAL) {
            balanceSync.recalculate(accountId, entity.getDate());
        }

        return mapper.toDTO(entity);
    }

    @Override
    public void createBulk(final UUID accountId, final List<CreateTransactionDTO> payload) {
        payload.forEach(normalizer::normalize);
        final List<String> errors = new ArrayList<>();
        for (int i = 0; i < payload.size(); i++) {
            try {
                validator.validate(payload.get(i));
            } catch (final InvalidTransactionException | DataNotFoundException e) {
                errors.add("Transaction " + (i + 1) + ": " + e.getMessage());
            }
        }
        if (!errors.isEmpty()) {
            throw new InvalidTransactionException(String.join("; ", errors));
        }
        final List<Transaction> entities = payload.stream()
                .map(mapper::fromDTO)
                .toList();
        final List<List<RuleEngine.Applied>> applied = entities.stream()
                .map(entity -> ruleEngine.applyActiveRules(entity, accountId))
                .toList();
        repository.persistBulk(accountId, entities);
        for (int i = 0; i < entities.size(); i++) {
            ruleEngine.record(entities.get(i), applied.get(i));
        }
        entities.stream()
                .filter(entity -> entity.getStatus() == TransactionStatus.FINAL)
                .map(Transaction::getDate)
                .min(LocalDate::compareTo)
                .ifPresent(from -> balanceSync.recalculate(accountId, from));
    }

    @Override
    public TransactionDTO read(final UUID id) throws DataNotFoundException {
        return mapper.toDTO(repository.findById(id));
    }

    @Override
    public ListDTO<TransactionDTO> read(final TransactionsFilterDTO filterParams,
            final AccessContext context) {
        final Set<UUID> accountIds =
                accountsRepository.findAccessibleIds(context, Permission.READ);
        final List<TransactionDTO> data = repository.findByFilter(accountIds, filterParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long dataCount = repository.countByFilter(accountIds, filterParams);
        return new ListDTO<>(data, dataCount);
    }

    @Override
    public TransactionTotalsDTO totals(final TransactionsFilterDTO filterParams,
            final AccessContext context) {
        return TransactionTotalsCalculator.calculate(repository.sumByFilter(
                        accountsRepository.findAccessibleIds(context, Permission.READ),
                        filterParams),
                exchangeRatesRepository.loadConverter(), reportingConfig.currency());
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
    public void update(final UUID id, final UpdateTransactionDTO payload)
            throws DataNotFoundException {
        final Transaction transaction = repository.findById(id);
        validator.validate(payload, transaction);
        final TransactionStatus previousStatus = transaction.getStatus();
        final Category previousCategory = transaction.getCategory();
        mapper.patchDTO(payload, transaction);
        clearAttributes(transaction, payload);
        lockManuallyChangedAttributes(transaction, payload);
        transaction.moveItemsFromCategory(previousCategory);

        if (payload.getItems() != null) {
            updateTransactionItems(transaction, payload.getItems());

            TransactionValidator.validateBalance(transaction, true);

            repository.merge(transaction);
        }

        // only final transactions count for the balance
        if (previousStatus != transaction.getStatus()) {
            balanceSync.recalculate(transaction.getAccountId(), transaction.getDate());
        }
    }

    private static void clearAttributes(final Transaction transaction,
            final UpdateTransactionDTO payload) {
        if (payload.isClearCategory()) {
            transaction.setCategory(null);
        }
        if (payload.isClearMerchant()) {
            transaction.setMerchant(null);
        }
    }

    /**
     * Attributes changed by the user are never overwritten by rules.
     */
    private static void lockManuallyChangedAttributes(final Transaction transaction,
            final UpdateTransactionDTO payload) {
        if (payload.getCategoryId() != null || payload.isClearCategory()) {
            transaction.getLockedAttributes().add(RuleEvaluator.CATEGORY);
        }
        if (payload.getMerchantId() != null || payload.isClearMerchant()) {
            transaction.getLockedAttributes().add(RuleEvaluator.MERCHANT);
        }
        if (payload.getExcluded() != null) {
            transaction.getLockedAttributes().add(RuleEvaluator.EXCLUDED);
        }
        if (payload.getKind() != null) {
            transaction.getLockedAttributes().add(RuleEvaluator.KIND);
        }
    }

    private void updateTransactionItems(final Transaction transaction,
            final List<UpdateTransactionItemDTO> items) {
        if (items.isEmpty()) {
            // If the items are empty, we need to derive an item from the transaction
            final TransactionItem item = new TransactionItem();
            item.setAmount(transaction.getAmount());
            item.setDescription(transaction.getName());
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

    /**
     * Balances are not recalculated, as drafts do not count for them. For the rollback behaviour
     * see {@link #apply}.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidTransactionException.class)
    public void updateDraft(final UpdateDraftTransactionDTO payload)
            throws DataNotFoundException {
        final Transaction transaction = repository.findById(payload.getTransactionId());
        DraftTransactionCorrection.validate(transaction, payload);

        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        DraftTransactionCorrection.apply(transaction, payload);
    }

    /**
     * The rules are checked before anything is changed, so a violated rule does not need to mark
     * the transaction for rollback. Within the transaction of a calling process, the process can
     * then report the violation as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = { InvalidTransactionException.class,
            InvalidStatusTransitionException.class })
    public void apply(final UUID id) throws DataNotFoundException {
        final Transaction transaction = repository.findById(id);
        transitionValidator.validateTransition(transaction, TransactionStatus.FINAL);

        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        transaction.setStatus(TransactionStatus.FINAL);
        balanceSync.recalculate(transaction.getAccountId(), transaction.getDate());
    }
}
