package com.cycrilabs.vuestra.accounting.core.balances.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationKind;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class BalancesRepository {
    private static final int BATCH_SIZE = 50;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public List<Balance> findByPeriod(final UUID accountId, final LocalDate from,
            final LocalDate to) {
        return entityManager.createNamedQuery(Balance.FIND_BY_ACCOUNT_AND_PERIOD, Balance.class)
                .setParameter("accountId", accountId)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    public Optional<Balance> findLatestOnOrBefore(final UUID accountId, final LocalDate date) {
        return entityManager.createNamedQuery(Balance.FIND_LATEST_ON_OR_BEFORE, Balance.class)
                .setParameter("accountId", accountId)
                .setParameter("date", date)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    /**
     * Deletes the balances of the account from the given date on; all if {@code null}.
     */
    public void deleteFrom(final UUID accountId, final LocalDate from) {
        entityManager.createNamedQuery(Balance.DELETE_FROM)
                .setParameter("accountId", accountId)
                .setParameter("from", from == null ? LocalDate.of(1900, 1, 1) : from)
                .executeUpdate();
    }

    public void persist(final List<Balance> balances) {
        for (int i = 0; i < balances.size(); i++) {
            if (i > 0 && i % BATCH_SIZE == 0) {
                entityManager.flush();
            }
            entityManager.persist(balances.get(i));
        }
    }

    /**
     * Finds the final entries of the account from the given date on (all if {@code null}),
     * ordered by date and time; entries without time come first.
     */
    public List<Entry> findFinalEntries(final UUID accountId, final LocalDate from) {
        return entityManager.createNamedQuery(Entry.FIND_FINAL_BY_ACCOUNT, Entry.class)
                .setParameter("accountId", accountId)
                .setParameter("status", TransactionStatus.FINAL)
                .setParameter("from", from == null ? LocalDate.of(1900, 1, 1) : from)
                .getResultList();
    }

    /**
     * Finds the date of the earliest final entry of the account, ignoring the given entry.
     */
    public Optional<LocalDate> findEarliestEntryDate(final UUID accountId, final UUID excludedId) {
        return Optional.ofNullable(
                entityManager.createNamedQuery(Entry.FIND_EARLIEST_DATE, LocalDate.class)
                        .setParameter("accountId", accountId)
                        .setParameter("status", TransactionStatus.FINAL)
                        .setParameter("excludedId", excludedId)
                        .getSingleResult());
    }

    public Optional<Valuation> findOpeningAnchor(final UUID accountId) {
        return entityManager.createNamedQuery(Valuation.FIND_BY_ACCOUNT_AND_KIND, Valuation.class)
                .setParameter("accountId", accountId)
                .setParameter("kind", ValuationKind.OPENING_ANCHOR)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    public List<UUID> findAccountsWithoutBalances() {
        return entityManager.createNamedQuery(Balance.FIND_ACCOUNTS_WITHOUT_BALANCES, UUID.class)
                .getResultList();
    }
}
