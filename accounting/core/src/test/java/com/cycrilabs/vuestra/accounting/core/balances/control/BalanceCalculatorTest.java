package com.cycrilabs.vuestra.accounting.core.balances.control;

import static com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.Movement.flow;
import static com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.Movement.trade;
import static com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.Movement.valuation;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.DailyBalance;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.Movement;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator.StartState;

class BalanceCalculatorTest {
    private static final LocalDate D1 = LocalDate.of(2026, 3, 1);
    private static final LocalDate D2 = D1.plusDays(1);
    private static final LocalDate D3 = D1.plusDays(2);
    private static final LocalDate D5 = D1.plusDays(4);

    private static BigDecimal amount(final String value) {
        return new BigDecimal(value);
    }

    private static DailyBalance day(final List<DailyBalance> balances, final LocalDate date) {
        return balances.stream().filter(b -> b.date().equals(date)).findFirst().orElseThrow();
    }

    @Test
    void openingBalancePlusFlowsEqualsEndingBalance() {
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.DEPOSITORY,
                null, List.of(
                        valuation(D1, amount("1000")),
                        flow(D2, amount("4000")),
                        flow(D2, amount("-1200")),
                        flow(D3, amount("-450.50"))), D5);

        assertThat(balances).extracting(DailyBalance::date)
                .containsExactly(D1, D2, D3, D3.plusDays(1), D5);
        assertThat(day(balances, D2).cashInflows()).isEqualByComparingTo("4000");
        assertThat(day(balances, D2).cashOutflows()).isEqualByComparingTo("1200");
        assertThat(day(balances, D2).balance()).isEqualByComparingTo("3800");
        assertThat(day(balances, D5).balance()).isEqualByComparingTo("3349.50");
        assertThat(day(balances, D5).nonCashBalance()).isEqualByComparingTo("0");
        // every day continues where the previous day ended
        for (int i = 1; i < balances.size(); i++) {
            assertThat(balances.get(i).startBalance())
                    .isEqualByComparingTo(balances.get(i - 1).balance());
        }
    }

    @Test
    void valuationSetsTheBalanceAtTheEndOfItsDayAndRecordsTheAdjustment() {
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.DEPOSITORY,
                null, List.of(
                        valuation(D1, amount("100")),
                        flow(D2, amount("-30")),
                        valuation(D2, amount("67")),
                        flow(D3, amount("10"))), D3);

        assertThat(day(balances, D2).cashAdjustments()).isEqualByComparingTo("-3");
        assertThat(day(balances, D2).balance()).isEqualByComparingTo("67");
        assertThat(day(balances, D3).balance()).isEqualByComparingTo("77");
    }

    @Test
    void liabilitiesGrowWithOutflowsAndShrinkWithInflows() {
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.CREDIT_CARD,
                null, List.of(
                        valuation(D1, amount("0")),
                        flow(D2, amount("-50")),
                        flow(D2, amount("-150")),
                        flow(D3, amount("120"))), D3);

        assertThat(day(balances, D2).balance()).isEqualByComparingTo("200");
        assertThat(day(balances, D3).balance()).isEqualByComparingTo("80");
    }

    @Test
    void nonCashAccountsChangeTheirNonCashBalance() {
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.LOAN, null,
                List.of(valuation(D1, amount("200000")), flow(D2, amount("950"))), D3);

        assertThat(day(balances, D2).nonCashInflows()).isEqualByComparingTo("950");
        assertThat(day(balances, D2).cashInflows()).isEqualByComparingTo("0");
        assertThat(day(balances, D3).nonCashBalance()).isEqualByComparingTo("199050");
        assertThat(day(balances, D3).cashBalance()).isEqualByComparingTo("0");

        final List<DailyBalance> property = BalanceCalculator.calculate(AccountType.PROPERTY,
                null, List.of(valuation(D1, amount("300000")), valuation(D3, amount("310000"))),
                D3);
        assertThat(day(property, D3).nonCashAdjustments()).isEqualByComparingTo("10000");
        assertThat(day(property, D3).balance()).isEqualByComparingTo("310000");
    }

    @Test
    void valuationsOfInvestmentAccountsWithoutHoldingsChangeTheCash() {
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.INVESTMENT,
                null, List.of(
                        valuation(D1, amount("500")),
                        flow(D2, amount("10000")),
                        valuation(D3, amount("10800"))), D3);

        assertThat(day(balances, D1).cashBalance()).isEqualByComparingTo("500");
        assertThat(day(balances, D3).cashAdjustments()).isEqualByComparingTo("300");
        assertThat(day(balances, D3).cashBalance()).isEqualByComparingTo("10800");
        assertThat(day(balances, D3).nonCashAdjustments()).isEqualByComparingTo("0");
        assertThat(day(balances, D3).nonCashBalance()).isEqualByComparingTo("0");
    }

    @Test
    void theFirstTradeKeepsTheOpeningBalance() {
        final DailyBalance beforeTrade = day(BalanceCalculator.calculate(AccountType.INVESTMENT,
                null, List.of(valuation(D1, amount("500"))), D2), D2);
        final TreeMap<LocalDate, BigDecimal> holdings = new TreeMap<>();
        holdings.put(D3, amount("100"));

        // only the days from the trade on are calculated again
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.INVESTMENT,
                new StartState(D2, beforeTrade.cashBalance(), beforeTrade.nonCashBalance()),
                List.of(trade(D3, amount("-100"), amount("100"))), holdings, D3);

        assertThat(day(balances, D3).cashBalance()).isEqualByComparingTo("400");
        assertThat(day(balances, D3).nonCashBalance()).isEqualByComparingTo("100");
        assertThat(day(balances, D3).netMarketFlows()).isEqualByComparingTo("0");
        assertThat(day(balances, D3).balance()).isEqualByComparingTo("500");
    }

    @Test
    void continuesFromAStartState() {
        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.DEPOSITORY,
                new StartState(D2, amount("500"), BigDecimal.ZERO),
                List.of(flow(D3, amount("-100"))), D3);

        assertThat(balances).hasSize(1);
        assertThat(balances.getFirst().startBalance()).isEqualByComparingTo("500");
        assertThat(balances.getFirst().balance()).isEqualByComparingTo("400");
    }

    @Test
    void backdatedEntriesChangeAllLaterDays() {
        final List<Movement> original =
                List.of(valuation(D1, amount("100")), flow(D3, amount("-10")));
        final List<Movement> withBackdated = List.of(valuation(D1, amount("100")),
                flow(D3, amount("-10")), flow(D2, amount("-25")));

        assertThat(day(BalanceCalculator.calculate(AccountType.DEPOSITORY, null, original, D5), D5)
                .balance()).isEqualByComparingTo("90");
        assertThat(day(BalanceCalculator.calculate(AccountType.DEPOSITORY, null, withBackdated,
                D5), D5).balance()).isEqualByComparingTo("65");
    }

    @Test
    void returnsNoBalancesWithoutMovements() {
        assertThat(BalanceCalculator.calculate(AccountType.DEPOSITORY, null, List.of(), D5))
                .isEmpty();
    }

    @Test
    void looksUpTheBalanceOfTheLastDayOnOrBeforeADate() {
        final TreeMap<LocalDate, BigDecimal> balances = new TreeMap<>();
        balances.put(D2, amount("10"));
        balances.put(D5, amount("20"));

        assertThat(BalanceCalculator.balanceAt(balances, D1)).isEqualByComparingTo("0");
        assertThat(BalanceCalculator.balanceAt(balances, D3)).isEqualByComparingTo("10");
        assertThat(BalanceCalculator.balanceAt(balances, D5)).isEqualByComparingTo("20");
    }


    @Test
    void tradesMoveValueBetweenCashAndHoldingsAndRecordMarketFlows() {
        final TreeMap<LocalDate, BigDecimal> holdings = new TreeMap<>();
        holdings.put(D2, amount("5000"));
        holdings.put(D3, amount("5800"));

        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.INVESTMENT,
                null, List.of(
                        valuation(D1, amount("0")),
                        flow(D1, amount("10000")),
                        // buy for 5000 plus 10 fee
                        trade(D2, amount("-5010"), amount("5000"))),
                holdings, D3);

        assertThat(day(balances, D1).balance()).isEqualByComparingTo("0");
        final DailyBalance buyDay = day(balances, D2);
        assertThat(buyDay.cashBalance()).isEqualByComparingTo("-5010");
        assertThat(buyDay.nonCashInflows()).isEqualByComparingTo("5000");
        assertThat(buyDay.netMarketFlows()).isEqualByComparingTo("0");
        assertThat(buyDay.nonCashBalance()).isEqualByComparingTo("5000");

        final DailyBalance marketDay = day(balances, D3);
        // the market value rose by 800 without any cash flow
        assertThat(marketDay.netMarketFlows()).isEqualByComparingTo("800");
        assertThat(marketDay.balance()).isEqualByComparingTo("790");
    }

    @Test
    void valuationsOfAccountsWithHoldingsCorrectTheCash() {
        final TreeMap<LocalDate, BigDecimal> holdings = new TreeMap<>();
        holdings.put(D1, amount("5000"));

        final List<DailyBalance> balances = BalanceCalculator.calculate(AccountType.INVESTMENT,
                null, List.of(trade(D1, amount("-5000"), amount("5000")),
                        valuation(D2, amount("5200"))), holdings, D2);

        assertThat(day(balances, D2).cashAdjustments()).isEqualByComparingTo("5200");
        assertThat(day(balances, D2).cashBalance()).isEqualByComparingTo("200");
        assertThat(day(balances, D2).nonCashBalance()).isEqualByComparingTo("5000");
    }
}
