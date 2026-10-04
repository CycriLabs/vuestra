package com.cycrilabs.vuestra.accounting.core.reporting.boundary;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Taggable;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

import io.quarkus.hibernate.orm.PersistenceUnit;

/**
 * Read-only queries for reports.
 */
@ApplicationScoped
public class ReportsRepository {
    private static final String TAGGABLE_TYPE_TRANSACTION = "transaction";

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    /**
     * Finds the final transactions of the period including their items.
     */
    public List<Transaction> findFinalTransactions(final LocalDate start, final LocalDate end) {
        return entityManager.createNamedQuery(Transaction.FIND_BY_STATUS_IN_PERIOD,
                        Transaction.class)
                .setParameter("status", TransactionStatus.FINAL)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    /**
     * Finds the tags of the given transactions.
     *
     * @return the tag IDs per transaction ID
     */
    public Map<UUID, Set<UUID>> findTransactionTags(final Collection<UUID> transactionIds) {
        final Map<UUID, Set<UUID>> tags = new HashMap<>();
        if (transactionIds.isEmpty()) {
            return tags;
        }
        entityManager.createNamedQuery(Taggable.FIND_BY_TYPE_AND_TAGGABLE_IDS, Taggable.class)
                .setParameter("type", TAGGABLE_TYPE_TRANSACTION)
                .setParameter("ids", transactionIds)
                .getResultStream()
                .forEach(taggable -> tags.computeIfAbsent(taggable.getTaggableId(),
                        id -> new HashSet<>()).add(taggable.getTag().getId()));
        return tags;
    }

    public List<Account> findAllAccounts() {
        return entityManager.createNamedQuery(Account.FIND_ALL, Account.class).getResultList();
    }

    /**
     * Finds the balances of all accounts in the period plus the last balance of each account
     * before the period.
     */
    public List<Balance> findBalances(final LocalDate start, final LocalDate end) {
        return entityManager.createNamedQuery(Balance.FIND_ALL_IN_PERIOD, Balance.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }
}
