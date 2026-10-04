package com.cycrilabs.vuestra.accounting.core.reporting.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountClassification;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportInterval;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter.Rate;
import com.cycrilabs.vuestra.accounting.core.reporting.control.NetWorthCalculator.AccountBalances;
import com.cycrilabs.vuestra.accounting.core.reporting.control.NetWorthCalculator.Point;

class NetWorthCalculatorTest {
    private static final LocalDate JAN = LocalDate.of(2026, 1, 1);
    private static final LocalDate FEB = LocalDate.of(2026, 2, 1);
    private static final LocalDate MAR = LocalDate.of(2026, 3, 1);

    private static TreeMap<LocalDate, BigDecimal> balances(final Object... dateAndBalance) {
        final TreeMap<LocalDate, BigDecimal> balances = new TreeMap<>();
        for (int i = 0; i < dateAndBalance.length; i += 2) {
            balances.put((LocalDate) dateAndBalance[i],
                    new BigDecimal((String) dateAndBalance[i + 1]));
        }
        return balances;
    }

    @Test
    void subtractsLiabilitiesFromAssetsAndConvertsCurrencies() {
        final CurrencyConverter converter = CurrencyConverter.of(
                List.of(new Rate("USD", "EUR", JAN, new BigDecimal("0.5"))));
        final List<Point> points = NetWorthCalculator.calculate(List.of(
                        new AccountBalances(AccountClassification.ASSET, "EUR",
                                balances(JAN, "1000", FEB.plusDays(10), "1500")),
                        new AccountBalances(AccountClassification.ASSET, "USD",
                                balances(FEB, "200")),
                        new AccountBalances(AccountClassification.LIABILITY, "EUR",
                                balances(JAN, "300", MAR, "100")),
                        // empty accounts need no exchange rate
                        new AccountBalances(AccountClassification.ASSET, "CHF", balances())),
                ReportDates.series(JAN, MAR, ReportInterval.MONTH), converter, "EUR");

        assertThat(points).extracting(Point::date).containsExactly(JAN, FEB, MAR);
        assertThat(points.get(0).netWorth()).isEqualByComparingTo("700");
        assertThat(points.get(1).assets()).isEqualByComparingTo("1100");
        assertThat(points.get(1).netWorth()).isEqualByComparingTo("800");
        assertThat(points.get(2).assets()).isEqualByComparingTo("1600");
        assertThat(points.get(2).liabilities()).isEqualByComparingTo("100");
        assertThat(points.get(2).netWorth()).isEqualByComparingTo("1500");
    }

    @Test
    void createsDateSeriesEndingWithTheEndDate() {
        assertThat(ReportDates.series(JAN, JAN.plusDays(2), ReportInterval.DAY))
                .containsExactly(JAN, JAN.plusDays(1), JAN.plusDays(2));
        assertThat(ReportDates.series(JAN, JAN.plusDays(10), ReportInterval.WEEK))
                .containsExactly(JAN, JAN.plusWeeks(1), JAN.plusDays(10));
        assertThat(ReportDates.series(JAN, JAN, ReportInterval.MONTH)).containsExactly(JAN);
    }
}
