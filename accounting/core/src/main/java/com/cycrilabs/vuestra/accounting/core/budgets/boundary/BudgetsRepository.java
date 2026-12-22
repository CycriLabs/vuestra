package com.cycrilabs.vuestra.accounting.core.budgets.boundary;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.budgets.entity.Budget;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class BudgetsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Budget entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public Optional<Budget> findByPeriod(final LocalDate startDate, final LocalDate endDate) {
        return entityManager.createNamedQuery(Budget.FIND_BY_PERIOD, Budget.class)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultStream()
                .findFirst();
    }

    /**
     * Finds the date of the earliest final entry of all accounts.
     */
    public Optional<LocalDate> findEarliestEntryDate() {
        return Optional.ofNullable(entityManager.createNamedQuery(Entry.FIND_EARLIEST_FINAL_DATE,
                        LocalDate.class)
                .setParameter("status", TransactionStatus.FINAL)
                .getSingleResult());
    }

    /**
     * Finds the date of the earliest final entry of the given accounts.
     */
    public Optional<LocalDate> findEarliestEntryDate(final Collection<UUID> accountIds) {
        return Optional.ofNullable(entityManager.createNamedQuery(
                        Entry.FIND_EARLIEST_FINAL_DATE_OF_ACCOUNTS, LocalDate.class)
                .setParameter("accountIds", accountIds)
                .setParameter("status", TransactionStatus.FINAL)
                .getSingleResult());
    }
}
