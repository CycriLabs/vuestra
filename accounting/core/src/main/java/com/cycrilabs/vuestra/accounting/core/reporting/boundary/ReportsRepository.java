package com.cycrilabs.vuestra.accounting.core.reporting.boundary;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Taggable;
import com.cycrilabs.vuestra.accounting.core.tags.entity.TaggableType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

import io.quarkus.hibernate.orm.PersistenceUnit;

/**
 * Read-only queries for reports.
 */
@ApplicationScoped
public class ReportsRepository {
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
     * Finds the final dividends of the period.
     */
    public List<Trade> findFinalDividends(final LocalDate start, final LocalDate end) {
        return entityManager.createNamedQuery(Trade.FIND_BY_TYPE_AND_STATUS_IN_PERIOD,
                        Trade.class)
                .setParameter("type", TradeType.DIVIDEND)
                .setParameter("status", TransactionStatus.FINAL)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    /**
     * Finds the final buys and sells of all investment accounts in chronological order.
     */
    public List<Trade> findFinalPositionTrades() {
        return entityManager.createNamedQuery(Trade.FIND_FINAL_POSITION_TRADES, Trade.class)
                .setParameter("status", TransactionStatus.FINAL)
                .setParameter("dividend", TradeType.DIVIDEND)
                .getResultList();
    }

    /**
     * The date of the first final trade, i.e. the first holding or dividend, of any investment
     * account; empty without trades.
     */
    public Optional<LocalDate> findEarliestFinalTradeDate() {
        return Optional.ofNullable(entityManager.createNamedQuery(Trade.FIND_EARLIEST_FINAL_DATE,
                        LocalDate.class)
                .setParameter("status", TransactionStatus.FINAL)
                .getSingleResult());
    }

    /**
     * Finds the tags of the given records.
     *
     * @param ids the IDs of the records
     * @param type the {@link TaggableType} of the records
     * @return the tag IDs per record ID
     */
    public Map<UUID, Set<UUID>> findTags(final Collection<UUID> ids, final String type) {
        final Map<UUID, Set<UUID>> tags = new HashMap<>();
        if (ids.isEmpty()) {
            return tags;
        }
        entityManager.createNamedQuery(Taggable.FIND_BY_TYPE_AND_TAGGABLE_IDS, Taggable.class)
                .setParameter("type", type)
                .setParameter("ids", ids)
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
