package com.cycrilabs.vuestra.accounting.core.transfers.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction_;
import com.cycrilabs.vuestra.accounting.core.transfers.control.TransferMatcher.Pair;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.RejectedTransfer;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class TransfersRepository {
    /**
     * Kinds of transactions that can be suggested as part of a transfer. Funds movements are
     * included, so that transfer legs that were never linked are found as well.
     */
    private static final Set<TransactionKind> MATCHABLE_KINDS =
            Set.of(TransactionKind.STANDARD, TransactionKind.FUNDS_MOVEMENT);
    /**
     * Lower bound for the date of match candidates if no start date is given.
     */
    private static final LocalDate EARLIEST_DATE = LocalDate.of(1900, 1, 1);

    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Transfer entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void remove(final Transfer entity) {
        entityManager.remove(entity);
    }

    public Transfer findById(final UUID id) throws DataNotFoundException {
        final Transfer entity = entityManager.find(Transfer.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No transfer with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    /**
     * Finds the transfers matching the filter from or to one of the accounts.
     */
    public List<Transfer> findByFilter(final TransfersFilterDTO filter,
            final Collection<UUID> accountIds) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Transfer> cq = cb.createQuery(Transfer.class);
        final Root<Transfer> root = cq.from(Transfer.class);

        cq.select(root).where(createPredicates(cb, root, filter, accountIds))
                .orderBy(cb.desc(root.get(Transfer_.CREATED)));

        final TypedQuery<Transfer> query = entityManager.createQuery(cq);
        query.setFirstResult(filter.getSkip().intValue());
        if (filter.getTop().intValue() > 0) {
            query.setMaxResults(filter.getTop().intValue());
        }
        return query.getResultList();
    }

    public Long countByFilter(final TransfersFilterDTO filter,
            final Collection<UUID> accountIds) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<Transfer> root = cq.from(Transfer.class);

        cq.select(cb.count(root)).where(createPredicates(cb, root, filter, accountIds));
        return entityManager.createQuery(cq).getSingleResult();
    }

    private static Predicate[] createPredicates(final CriteriaBuilder cb,
            final Root<Transfer> root, final TransfersFilterDTO filter,
            final Collection<UUID> accountIds) {
        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.or(
                root.get(Transfer_.outflowTransaction).get(Transaction_.ACCOUNT_ID)
                        .in(accountIds),
                root.get(Transfer_.inflowTransaction).get(Transaction_.ACCOUNT_ID)
                        .in(accountIds)));
        if (Objects.nonNull(filter.getStatus()) && !filter.getStatus().isEmpty()) {
            predicates.add(root.get(Transfer_.STATUS).in(filter.getStatus()));
        }
        if (filter.getTransactionId() != null) {
            predicates.add(cb.or(
                    cb.equal(root.get(Transfer_.outflowTransaction).get(Transaction_.ID),
                            filter.getTransactionId()),
                    cb.equal(root.get(Transfer_.inflowTransaction).get(Transaction_.ID),
                            filter.getTransactionId())));
        }
        return predicates.toArray(Predicate[]::new);
    }

    /**
     * Checks whether the given transaction is already part of a transfer.
     */
    public boolean isLinked(final Transaction transaction) {
        return !entityManager.createNamedQuery(Transfer.FIND_BY_TRANSACTION, Transfer.class)
                .setParameter("transaction", transaction)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }

    /**
     * Finds final transactions of the accounts that are not part of a transfer and may be
     * suggested as one.
     *
     * @param since only transactions on or after this date; all if {@code null}
     */
    public List<Transaction> findMatchCandidates(final Collection<UUID> accountIds,
            final LocalDate since) {
        return entityManager.createNamedQuery(Transfer.FIND_MATCH_CANDIDATES, Transaction.class)
                .setParameter("accountIds", accountIds)
                .setParameter("status", TransactionStatus.FINAL)
                .setParameter("kinds", MATCHABLE_KINDS)
                .setParameter("since", since == null ? EARLIEST_DATE : since)
                .getResultList();
    }

    public void persistRejection(final Transfer transfer) {
        final UUID outflowId = transfer.getOutflowTransaction().getId();
        final UUID inflowId = transfer.getInflowTransaction().getId();
        if (findRejectedPairs().contains(new Pair(outflowId, inflowId))) {
            return;
        }
        final RejectedTransfer rejection = new RejectedTransfer();
        rejection.setOutflowTransactionId(outflowId);
        rejection.setInflowTransactionId(inflowId);
        rejection.setCreator(authenticatedUser.getCreator());
        entityManager.persist(rejection);
    }

    /**
     * Removes a former rejection, e.g. when the user links the transactions manually.
     */
    public void deleteRejection(final UUID outflowTransactionId, final UUID inflowTransactionId) {
        entityManager.createNamedQuery(RejectedTransfer.DELETE_PAIR)
                .setParameter("outflow", outflowTransactionId)
                .setParameter("inflow", inflowTransactionId)
                .executeUpdate();
    }

    public Set<Pair> findRejectedPairs() {
        return entityManager.createNamedQuery(RejectedTransfer.FIND_ALL, RejectedTransfer.class)
                .getResultStream()
                .map(r -> new Pair(r.getOutflowTransactionId(), r.getInflowTransactionId()))
                .collect(Collectors.toSet());
    }
}
