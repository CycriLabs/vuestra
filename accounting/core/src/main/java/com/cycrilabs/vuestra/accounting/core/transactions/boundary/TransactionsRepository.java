package com.cycrilabs.vuestra.accounting.core.transactions.boundary;

import static java.util.function.Predicate.not;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category_;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry_;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;
import com.cycrilabs.vuestra.accounting.core.transactions.control.TransactionTotalsCalculator.DailySum;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;
import io.quarkus.logging.Log;

@RequiredArgsConstructor
@ApplicationScoped
public class TransactionsRepository {
    private static final int BATCH_SIZE = 50;
    /**
     * Fields of the API that are stored differently in the entity; the issue date is stored as
     * date and time.
     */
    private static final Map<String, List<String>> SORT_FIELDS = Map.of(
            "issueDate", List.of(Entry_.DATE, Entry_.TIME),
            "description", List.of(Entry_.NAME));

    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final UUID accountId, final Transaction entity) {
        final Account account = entityManager.getReference(Account.class, accountId);
        persist(entity, account);
    }

    public void persistBulk(final UUID accountId, final List<Transaction> entities) {
        Account account = entityManager.getReference(Account.class, accountId);
        for (int i = 0; i < entities.size(); i++) {
            if (i > 0 && i % BATCH_SIZE == 0) {
                Log.info("Flushing and clearing the entity manager.");
                entityManager.flush();
                entityManager.clear();
                account = entityManager.getReference(Account.class, accountId);
            }

            final Transaction entity = entities.get(i);
            persist(entity, account);
        }
    }

    private void persist(final Transaction entity, final Account account) {
        entity.setAccount(account);
        entity.setCurrency(account.getCurrency());
        prepareCategory(entity);

        entity.setCreator(authenticatedUser.getCreator());
        entity.getItems().forEach(item -> {
            prepareCategory(item);

            item.setTransaction(entity);
            item.setCreator(authenticatedUser.getCreator());
        });

        entityManager.persist(entity);
    }

    public void merge(final Transaction transaction) {
        transaction.getItems().forEach(item -> {
            prepareCategory(item);

            item.setTransaction(transaction);
            if (item.getCreator() == null) {
                item.setCreator(authenticatedUser.getCreator());
            }
        });
    }

    public Transaction findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger SQL request instead of getReference for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if entity is not found
        // instead, null is returned
        final Transaction entity = entityManager.find(Transaction.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No transaction with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public List<Transaction> findByFilter(final Collection<UUID> accountIds,
            final TransactionsFilterDTO filterParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Transaction> cq = cb.createQuery(Transaction.class);
        final Root<Transaction> root = cq.from(Transaction.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filterParams, accountIds);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, filterParams));

        final TypedQuery<Transaction> query = entityManager.createQuery(cq);
        if (filterParams.getSkip() != null) {
            query.setFirstResult(filterParams.getSkip().intValue());
        }
        // no top means no limit, e.g. for the chart data of an account
        if (filterParams.getTop() != null && filterParams.getTop().intValue() > 0) {
            query.setMaxResults(filterParams.getTop().intValue());
        }
        return query.getResultList();
    }

    public Long countByFilter(final Collection<UUID> accountIds,
            final TransactionsFilterDTO filterParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Transaction> root = query.from(Transaction.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filterParams, accountIds);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * Sums the negative and positive amounts of all transactions of the accounts matching the
     * filter per currency and day; paging and sorting are ignored.
     */
    public List<DailySum> sumByFilter(final Collection<UUID> accountIds,
            final TransactionsFilterDTO filterParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Tuple> query = cb.createTupleQuery();
        final Root<Transaction> root = query.from(Transaction.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filterParams, accountIds);
        final Expression<BigDecimal> amount = root.get(Entry_.amount);
        final Expression<BigDecimal> zero = cb.literal(BigDecimal.ZERO);
        final Expression<String> currency = root.get(Entry_.currency);
        final Expression<LocalDate> date = root.get(Entry_.date);
        final Expression<BigDecimal> debit = cb.sum(
                cb.<BigDecimal>selectCase().when(cb.lessThan(amount, zero), amount)
                        .otherwise(zero));
        final Expression<BigDecimal> credit = cb.sum(
                cb.<BigDecimal>selectCase().when(cb.greaterThan(amount, zero), amount)
                        .otherwise(zero));

        query.multiselect(currency, date, debit, credit)
                .where(predicates.toArray(Predicate[]::new))
                .groupBy(currency, date);

        return entityManager.createQuery(query)
                .getResultList()
                .stream()
                .map(tuple -> new DailySum(tuple.get(currency), tuple.get(date),
                        tuple.get(debit), tuple.get(credit)))
                .toList();
    }

    public List<Transaction> findByFilter(final UUID accountId,
            final TransactionsFilterDTO filterParams) {
        return findByFilter(Set.of(accountId), filterParams);
    }

    public Long countByFilter(final UUID accountId, final TransactionsFilterDTO filterParams) {
        return countByFilter(Set.of(accountId), filterParams);
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Transaction> root,
            final TransactionsFilterDTO filterParams, final Collection<UUID> accountIds) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(root.get(Transaction_.ACCOUNT_ID).in(accountIds));
        if (Objects.nonNull(filterParams.getDescription()) && !filterParams.getDescription()
                .isBlank()) {
            predicates.add(cb.like(cb.lower(root.get(Transaction_.NAME)),
                    "%" + filterParams.getDescription().toLowerCase() + "%"));
        }
        if (Objects.nonNull(filterParams.getStartDate())) {
            predicates.add(cb.not(issuedBefore(cb, root, filterParams.getStartDate())));
        }
        if (Objects.nonNull(filterParams.getEndDate())) {
            predicates.add(issuedBefore(cb, root, filterParams.getEndDate()));
        }
        if (Objects.nonNull(filterParams.getStatus()) && !filterParams.getStatus().isEmpty()) {
            predicates.add(root.get(Transaction_.STATUS).in(filterParams.getStatus()));
        } else {
            predicates.add(cb.notEqual(root.get(Transaction_.STATUS), TransactionStatus.DISCARD));
        }
        if (Objects.nonNull(filterParams.getCategory()) && !filterParams.getCategory().isEmpty()) {
            final Set<UUID> categories = filterParams.getCategory()
                    .stream()
                    .filter(not(TransactionsFilterDTO.UNCATEGORIZED::equalsIgnoreCase))
                    .map(UUID::fromString)
                    .collect(Collectors.toSet());
            final boolean filterByUncategorized = filterParams.getCategory()
                    .stream()
                    .anyMatch(TransactionsFilterDTO.UNCATEGORIZED::equalsIgnoreCase);
            // if categories are provided, we filter by them. In addition, if the uncategorized
            // filter is applied, we also filter by uncategorized transactions
            final List<Predicate> categoryPredicates = new ArrayList<>();
            // Add predicate for specific category IDs if any are provided
            if (!categories.isEmpty()) {
                categoryPredicates.add(root.get(Transaction_.CATEGORY)
                        .get(Category_.ID)
                        .in(categories));
            }

            // Add predicate for uncategorized transactions if requested
            if (filterByUncategorized) {
                categoryPredicates.add(cb.isNull(root.get(Transaction_.CATEGORY)));
            }

            // Combine category predicates with OR logic (uncategorized OR matching categories)
            if (!categoryPredicates.isEmpty()) {
                predicates.add(cb.or(categoryPredicates.toArray(new Predicate[0])));
            }
        }
        return predicates;
    }

    /**
     * Creates a predicate that matches entries issued strictly before the given timestamp. The
     * timestamp of an entry is its date plus its optional time (start of day if missing).
     */
    private static Predicate issuedBefore(final CriteriaBuilder cb, final Root<Transaction> root,
            final LocalDateTime timestamp) {
        final Expression<LocalTime> time =
                cb.coalesce(root.get(Entry_.time), cb.literal(LocalTime.MIDNIGHT));
        return cb.or(
                cb.lessThan(root.get(Entry_.date), timestamp.toLocalDate()),
                cb.and(cb.equal(root.get(Entry_.date), timestamp.toLocalDate()),
                        cb.lessThan(time, timestamp.toLocalTime())));
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Transaction> root,
            final TransactionsFilterDTO filterParams) {
        if (Objects.isNull(filterParams.getSort()) || filterParams.getSort().isEmpty()) {
            return List.of(cb.desc(root.get(Entry_.DATE)), cb.desc(root.get(Entry_.TIME)));
        }

        return filterParams.getSort()
                .stream()
                .flatMap(sortParams -> SORT_FIELDS.getOrDefault(sortParams.getField(),
                                List.of(sortParams.getField()))
                        .stream()
                        .map(field -> sortParams.getOrder() == SortOrder.DESC
                                      ? cb.desc(root.get(field))
                                      : cb.asc(root.get(field))))
                .toList();
    }

    private void prepareCategory(final Transaction entity) {
        if (entity.getCategory() == null || entity.getCategory().getId() == null) {
            return;
        }

        final Category category =
                entityManager.getReference(Category.class, entity.getCategory().getId());
        entity.setCategory(category);
    }

    private void prepareCategory(final TransactionItem entity) {
        if (entity.getCategory() == null || entity.getCategory().getId() == null) {
            return;
        }

        final Category category =
                entityManager.getReference(Category.class, entity.getCategory().getId());
        entity.setCategory(category);
    }
}
