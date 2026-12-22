package com.cycrilabs.vuestra.accounting.core.investments.boundary;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.DividendSyncState;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.SecurityDividend;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsSyncState;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Holding;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.marketdata.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.accounting.core.securityicons.entity.SecurityIcon;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class InvestmentsRepository {
    private static final int BATCH_SIZE = 50;

    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Security entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void persist(final SecurityPrice entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void persist(final Trade entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void remove(final Trade entity) {
        entityManager.remove(entity);
    }

    /**
     * Removes the security together with its prices, its watchlist entry, its stored key
     * figures, its stored dividends and its stored earnings.
     */
    public void remove(final Security entity) {
        entityManager.createNamedQuery(SecurityDividend.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(DividendSyncState.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(EarningsEvent.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(EarningsSyncState.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(SecurityFundamentals.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(SecurityIcon.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(SecurityPrice.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.createNamedQuery(WatchlistEntry.DELETE_BY_SECURITY)
                .setParameter("security", entity)
                .executeUpdate();
        entityManager.remove(entity);
    }

    public Security findSecurity(final UUID id) throws DataNotFoundException {
        final Security entity = entityManager.find(Security.class, id);
        if (entity == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("No security with given ID \"{0}\" found", id));
        }
        return entity;
    }

    public List<Security> findAllSecurities() {
        return entityManager.createNamedQuery(Security.FIND_ALL, Security.class).getResultList();
    }

    public Optional<Security> findSecurityByIdentity(final String ticker,
            final String exchangeOperatingMic) {
        return entityManager.createNamedQuery(Security.FIND_BY_IDENTITY, Security.class)
                .setParameter("ticker", ticker)
                .setParameter("exchangeOperatingMic", exchangeOperatingMic)
                .getResultStream()
                .findFirst();
    }

    public Optional<Security> findSecurityByIsin(final String isin) {
        return entityManager.createNamedQuery(Security.FIND_BY_ISIN, Security.class)
                .setParameter("isin", isin)
                .getResultStream()
                .findFirst();
    }

    public Optional<SecurityPrice> findPrice(final Security security, final LocalDate date) {
        return entityManager.createNamedQuery(SecurityPrice.FIND_BY_SECURITY_AND_DATE,
                        SecurityPrice.class)
                .setParameter("security", security)
                .setParameter("date", date)
                .getResultStream()
                .findFirst();
    }

    public List<SecurityPrice> findPrices(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return List.of();
        }
        return entityManager.createNamedQuery(SecurityPrice.FIND_BY_SECURITIES,
                        SecurityPrice.class)
                .setParameter("securityIds", securityIds)
                .getResultList();
    }

    /**
     * Returns the latest known price per security; securities without a price are missing.
     */
    public Map<UUID, SecurityPrice> findLatestPrices(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return Map.of();
        }
        final Map<UUID, SecurityPrice> prices = new HashMap<>();
        entityManager.createNamedQuery(SecurityPrice.FIND_LATEST_BY_SECURITIES,
                        SecurityPrice.class)
                .setParameter("securityIds", securityIds)
                .getResultStream()
                .forEach(price -> prices.put(price.getSecurity().getId(), price));
        return prices;
    }

    /**
     * Returns the known prices per security, ordered by date.
     */
    public Map<UUID, NavigableMap<LocalDate, BigDecimal>> findPriceSeries(
            final Collection<UUID> securityIds) {
        final Map<UUID, NavigableMap<LocalDate, BigDecimal>> prices = new HashMap<>();
        for (final SecurityPrice price : findPrices(securityIds)) {
            prices.computeIfAbsent(price.getSecurity().getId(), id -> new TreeMap<>())
                    .put(price.getDate(), price.getPrice());
        }
        return prices;
    }

    public Trade findTrade(final UUID id) throws DataNotFoundException {
        final Trade entity = entityManager.find(Trade.class, id);
        if (entity == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("No trade with given ID \"{0}\" found", id));
        }
        return entity;
    }

    /**
     * Finds the final trades of the account in chronological order.
     */
    public List<Trade> findFinalTrades(final UUID accountId) {
        return entityManager.createNamedQuery(Trade.FIND_FINAL_BY_ACCOUNT, Trade.class)
                .setParameter("accountId", accountId)
                .setParameter("status", TransactionStatus.FINAL)
                .getResultList();
    }

    /**
     * The securities held at the end of the day: those with a positive quantity summed over the
     * final trades of the accounts.
     */
    public List<UUID> findHeldSecurityIds(final Collection<UUID> accountIds,
            final LocalDate date) {
        return entityManager.createNamedQuery(Trade.FIND_HELD_SECURITY_IDS, UUID.class)
                .setParameter("accountIds", accountIds)
                .setParameter("status", TransactionStatus.FINAL)
                .setParameter("dividend", TradeType.DIVIDEND)
                .setParameter("date", date)
                .getResultList();
    }

    public List<UUID> findAccountsTrading(final Security security) {
        return entityManager.createNamedQuery(Trade.FIND_ACCOUNTS_BY_SECURITY, UUID.class)
                .setParameter("security", security)
                .getResultList();
    }

    /**
     * Replaces all holdings of the account.
     */
    public void replaceHoldings(final UUID accountId, final List<Holding> holdings) {
        entityManager.createNamedQuery(Holding.DELETE_BY_ACCOUNT)
                .setParameter("accountId", accountId)
                .executeUpdate();
        for (int i = 0; i < holdings.size(); i++) {
            if (i > 0 && i % BATCH_SIZE == 0) {
                entityManager.flush();
            }
            entityManager.persist(holdings.get(i));
        }
    }

    /**
     * Finds the holdings of the account on the last day on or before the given date.
     */
    public List<Holding> findLatestHoldings(final UUID accountId, final LocalDate date) {
        return entityManager.createNamedQuery(Holding.FIND_LATEST_BY_ACCOUNT, Holding.class)
                .setParameter("accountId", accountId)
                .setParameter("date", date)
                .getResultList();
    }
}
