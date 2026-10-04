package com.cycrilabs.vuestra.accounting.core.balances.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountBalanceType;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.boundary.BalancesRepository;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.DailyBalance;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.Movement;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.StartState;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.control.HoldingsCalculator;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Holding;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

import io.quarkus.hibernate.orm.PersistenceUnit;

/**
 * Keeps the daily balances and the current balance of accounts in sync with their entries. Every
 * change of a final entry must be followed by a call to {@link #recalculate(UUID, LocalDate)} in
 * the same transaction.
 */
@ApplicationScoped
public class AccountBalanceSync {
    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;
    @Inject
    BalancesRepository repository;
    @Inject
    InvestmentsRepository investmentsRepository;
    @Inject
    ExchangeRatesRepository exchangeRatesRepository;

    /**
     * Recalculates the balances of the account from the given date on. The account is locked
     * for the rest of the transaction, so that concurrent changes are calculated one after the
     * other.
     *
     * @param accountId the account to recalculate
     * @param from the earliest date whose balance may have changed; {@code null} to recalculate
     *             all balances
     */
    @Transactional(Transactional.TxType.MANDATORY)
    public void recalculate(final UUID accountId, final LocalDate from) {
        entityManager.flush();
        final Account account =
                entityManager.find(Account.class, accountId, LockModeType.PESSIMISTIC_WRITE);

        final LocalDate effectiveFrom = moveOpeningAnchor(account) ? null : from;
        final StartState start = effectiveFrom == null
                                 ? null
                                 : repository.findLatestOnOrBefore(accountId,
                                                 effectiveFrom.minusDays(1))
                                         .map(balance -> new StartState(balance.getDate(),
                                                 balance.getCashBalance(),
                                                 balance.getNonCashBalance()))
                                         .orElse(null);
        final LocalDate recalculateFrom = start == null ? null : start.date().plusDays(1);

        final List<Movement> movements = repository.findFinalEntries(accountId, recalculateFrom)
                .stream()
                .map(AccountBalanceSync::toMovement)
                .toList();
        final LocalDate today = LocalDate.now();
        final List<DailyBalance> balances = BalanceCalculator.calculate(account.getType(), start,
                movements, recalculateHoldings(account, today), today);

        repository.deleteFrom(accountId, recalculateFrom);
        repository.persist(balances.stream()
                .map(balance -> toEntity(account, balance))
                .toList());

        updateCurrentBalance(account, start, balances, today);
    }

    /**
     * Recalculates the holdings of an investment account from its trades.
     *
     * @return the market value of the holdings per day or {@code null} if the account has no
     *         trades
     */
    private NavigableMap<LocalDate, BigDecimal> recalculateHoldings(final Account account,
            final LocalDate today) {
        if (account.getType().balanceType() != AccountBalanceType.INVESTMENT) {
            return null;
        }
        // dividends do not change the quantities held
        final List<Trade> trades = investmentsRepository.findFinalTrades(account.getId())
                .stream()
                .filter(trade -> !trade.isDividend())
                .toList();
        if (trades.isEmpty()) {
            investmentsRepository.replaceHoldings(account.getId(), List.of());
            return null;
        }

        final HoldingsCalculator.Result result = HoldingsCalculator.calculate(
                trades.stream()
                        .map(trade -> new HoldingsCalculator.TradeLine(trade.getDate(),
                                trade.getSecurity().getId(), trade.getSecurity().getCurrency(),
                                trade.getQty(), trade.getPrice()))
                        .toList(),
                investmentsRepository.findPriceSeries(trades.stream()
                        .map(trade -> trade.getSecurity().getId())
                        .collect(Collectors.toSet())),
                exchangeRatesRepository.loadConverter(),
                account.getCurrency(),
                today);
        investmentsRepository.replaceHoldings(account.getId(), result.holdings()
                .stream()
                .map(line -> {
                    final Holding holding = new Holding();
                    holding.setAccountId(account.getId());
                    holding.setSecurityId(line.securityId());
                    holding.setDate(line.date());
                    holding.setQty(line.qty());
                    holding.setPrice(line.price());
                    holding.setAmount(line.amount());
                    holding.setCurrency(line.currency());
                    return holding;
                })
                .toList());
        return result.values();
    }

    /**
     * The opening balance must precede all other entries. If an entry was added before it, the
     * opening balance is moved to the day before that entry.
     *
     * @return whether the opening balance was moved
     */
    private boolean moveOpeningAnchor(final Account account) {
        final Optional<Valuation> anchor = repository.findOpeningAnchor(account.getId());
        if (anchor.isEmpty()) {
            return false;
        }
        final Optional<LocalDate> earliest =
                repository.findEarliestEntryDate(account.getId(), anchor.get().getId());
        if (earliest.isEmpty() || anchor.get().getDate().isBefore(earliest.get())) {
            return false;
        }
        anchor.get().setDate(earliest.get().minusDays(1));
        anchor.get().setTime(null);
        entityManager.flush();
        return true;
    }

    private static void updateCurrentBalance(final Account account, final StartState start,
            final List<DailyBalance> balances, final LocalDate today) {
        BigDecimal cash = start == null ? BigDecimal.ZERO : start.cashBalance();
        BigDecimal nonCash = start == null ? BigDecimal.ZERO : start.nonCashBalance();
        // entries in the future do not change the current balance
        for (final DailyBalance balance : balances) {
            if (balance.date().isAfter(today)) {
                break;
            }
            cash = balance.cashBalance();
            nonCash = balance.nonCashBalance();
        }
        account.setCashBalance(cash);
        account.setBalance(cash.add(nonCash));
    }

    private static Movement toMovement(final Entry entry) {
        return switch (entry) {
            case final Valuation valuation ->
                    Movement.valuation(valuation.getDate(), valuation.getAmount());
            // dividends are cash inflows that do not change the holdings
            case final Trade trade when trade.isDividend() ->
                    Movement.flow(trade.getDate(), trade.getAmount());
            case final Trade trade ->
                    Movement.trade(trade.getDate(), trade.getAmount(), trade.getValue());
            default -> Movement.flow(entry.getDate(), entry.getAmount());
        };
    }

    private static Balance toEntity(final Account account, final DailyBalance daily) {
        final Balance balance = new Balance();
        balance.setAccountId(account.getId());
        balance.setCurrency(account.getCurrency());
        balance.setDate(daily.date());
        balance.setStartCashBalance(daily.startCashBalance());
        balance.setStartNonCashBalance(daily.startNonCashBalance());
        balance.setCashInflows(daily.cashInflows());
        balance.setCashOutflows(daily.cashOutflows());
        balance.setNonCashInflows(daily.nonCashInflows());
        balance.setNonCashOutflows(daily.nonCashOutflows());
        balance.setNetMarketFlows(daily.netMarketFlows());
        balance.setCashAdjustments(daily.cashAdjustments());
        balance.setNonCashAdjustments(daily.nonCashAdjustments());
        balance.setCashBalance(daily.cashBalance());
        balance.setNonCashBalance(daily.nonCashBalance());
        balance.setBalance(daily.balance());
        return balance;
    }
}
