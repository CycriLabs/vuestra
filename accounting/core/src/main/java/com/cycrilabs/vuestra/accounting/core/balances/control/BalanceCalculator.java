package com.cycrilabs.vuestra.accounting.core.balances.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountBalanceType;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.shared.entity.MoneyDirection;

/**
 * Calculates the daily balances of an account from its entries.
 * <ul>
 *     <li>Transactions are flows. Their amount follows {@link MoneyDirection} (positive is an
 *     inflow into the account). Assets grow with inflows; liabilities (where a positive balance
 *     is the amount owed) shrink with inflows.</li>
 *     <li>Flows of {@link AccountBalanceType#CASH cash} and
 *     {@link AccountBalanceType#INVESTMENT investment} accounts change the cash balance, flows of
 *     {@link AccountBalanceType#NON_CASH non-cash} accounts the non-cash balance.</li>
 *     <li>A valuation sets the total balance at the end of its day, after all flows of that day.
 *     The difference to the calculated balance is recorded as adjustment: of the cash balance
 *     for cash accounts, of the non-cash balance otherwise (e.g. the market value of the
 *     holdings of an investment account).</li>
 * </ul>
 * The calculator is free of side effects, so that the balance invariants can be tested without
 * a database.
 */
public final class BalanceCalculator {
    private BalanceCalculator() {
    }

    /**
     * A balance-relevant entry.
     *
     * @param date the booking date
     * @param amount the amount of a transaction or the absolute balance of a valuation
     * @param valuation whether the entry is a valuation
     */
    public record Movement(LocalDate date, BigDecimal amount, boolean valuation) {
        public static Movement flow(final LocalDate date, final BigDecimal amount) {
            return new Movement(date, amount, false);
        }

        public static Movement valuation(final LocalDate date, final BigDecimal amount) {
            return new Movement(date, amount, true);
        }
    }

    /**
     * Balances at the end of the day before the calculated period.
     */
    public record StartState(LocalDate date, BigDecimal cashBalance, BigDecimal nonCashBalance) {
    }

    /**
     * Balance of an account at the end of a day and the flows that led to it.
     */
    public record DailyBalance(LocalDate date,
                               BigDecimal startCashBalance, BigDecimal startNonCashBalance,
                               BigDecimal cashInflows, BigDecimal cashOutflows,
                               BigDecimal nonCashInflows, BigDecimal nonCashOutflows,
                               BigDecimal cashAdjustments, BigDecimal nonCashAdjustments,
                               BigDecimal cashBalance, BigDecimal nonCashBalance) {
        public BigDecimal startBalance() {
            return startCashBalance.add(startNonCashBalance);
        }

        public BigDecimal balance() {
            return cashBalance.add(nonCashBalance);
        }
    }

    /**
     * Calculates one balance per day after the start state up to the end date.
     *
     * @param type the account type
     * @param start the balances before the first calculated day; {@code null} to start with
     *              zero balances on the day of the first movement
     * @param movements the movements after the start date, in any order; for several valuations
     *                  on the same day, the last one in the list wins
     * @param endDate the last calculated day; extended to the last movement if earlier
     * @return the daily balances, ordered by date
     */
    public static List<DailyBalance> calculate(final AccountType type, final StartState start,
            final List<Movement> movements, final LocalDate endDate) {
        final TreeMap<LocalDate, List<Movement>> byDate = new TreeMap<>();
        for (final Movement movement : movements) {
            byDate.computeIfAbsent(movement.date(), date -> new ArrayList<>()).add(movement);
        }
        if (start == null && byDate.isEmpty()) {
            return List.of();
        }

        final LocalDate firstDay = start == null ? byDate.firstKey() : start.date().plusDays(1);
        final LocalDate lastDay = byDate.isEmpty() || byDate.lastKey().isBefore(endDate)
                                  ? endDate
                                  : byDate.lastKey();
        BigDecimal cash = start == null ? BigDecimal.ZERO : start.cashBalance();
        BigDecimal nonCash = start == null ? BigDecimal.ZERO : start.nonCashBalance();

        final List<DailyBalance> balances = new ArrayList<>();
        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            final DailyBalance balance =
                    calculateDay(type, day, cash, nonCash, byDate.getOrDefault(day, List.of()));
            balances.add(balance);
            cash = balance.cashBalance();
            nonCash = balance.nonCashBalance();
        }
        return balances;
    }

    private static DailyBalance calculateDay(final AccountType type, final LocalDate day,
            final BigDecimal startCash, final BigDecimal startNonCash,
            final List<Movement> movements) {
        BigDecimal inflows = BigDecimal.ZERO;
        BigDecimal outflows = BigDecimal.ZERO;
        BigDecimal valuation = null;
        for (final Movement movement : movements) {
            if (movement.valuation()) {
                valuation = movement.amount();
            } else if (MoneyDirection.isInflow(movement.amount())) {
                inflows = inflows.add(movement.amount());
            } else {
                outflows = outflows.add(movement.amount().negate());
            }
        }

        final boolean cashFlows = type.balanceType() != AccountBalanceType.NON_CASH;
        final BigDecimal change = type.isAsset()
                                  ? inflows.subtract(outflows)
                                  : outflows.subtract(inflows);
        BigDecimal cash = cashFlows ? startCash.add(change) : startCash;
        BigDecimal nonCash = cashFlows ? startNonCash : startNonCash.add(change);

        BigDecimal cashAdjustment = BigDecimal.ZERO;
        BigDecimal nonCashAdjustment = BigDecimal.ZERO;
        if (valuation != null) {
            final BigDecimal difference = valuation.subtract(cash.add(nonCash));
            if (type.balanceType() == AccountBalanceType.CASH) {
                cashAdjustment = difference;
                cash = cash.add(difference);
            } else {
                nonCashAdjustment = difference;
                nonCash = nonCash.add(difference);
            }
        }

        final BigDecimal zero = BigDecimal.ZERO;
        return new DailyBalance(day, startCash, startNonCash,
                cashFlows ? inflows : zero, cashFlows ? outflows : zero,
                cashFlows ? zero : inflows, cashFlows ? zero : outflows,
                cashAdjustment, nonCashAdjustment, cash, nonCash);
    }

    /**
     * Returns the balance at the end of the given day from a list of daily balances, i.e. the
     * balance of the last day on or before the given day.
     *
     * @return the balance or zero if there is no balance on or before the day
     */
    public static BigDecimal balanceAt(final NavigableMap<LocalDate, BigDecimal> balances,
            final LocalDate day) {
        final Map.Entry<LocalDate, BigDecimal> entry = balances.floorEntry(day);
        return entry == null ? BigDecimal.ZERO : entry.getValue();
    }
}
