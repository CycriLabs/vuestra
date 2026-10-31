package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter.Rate;
import com.cycrilabs.vuestra.accounting.core.transactions.control.TransactionTotalsCalculator.DailySum;

class TransactionTotalsCalculatorTest {
    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate FEB_1 = LocalDate.of(2026, 2, 1);
    private static final CurrencyConverter CONVERTER = CurrencyConverter.of(List.of(
            new Rate("USD", "EUR", JAN_1, amount("0.5")),
            new Rate("USD", "EUR", FEB_1, amount("0.8"))));

    private static BigDecimal amount(final String value) {
        return new BigDecimal(value);
    }

    @Test
    void returnsZeroTotalsWithoutTransactions() {
        final TransactionTotalsDTO totals =
                TransactionTotalsCalculator.calculate(List.of(), CONVERTER, "EUR");

        assertThat(totals.getCurrency()).isEqualTo("EUR");
        assertThat(totals.getDebit()).isEqualByComparingTo("0");
        assertThat(totals.getCredit()).isEqualByComparingTo("0");
    }

    @Test
    void sumsDebitAndCreditAsPositiveTotals() {
        final TransactionTotalsDTO totals = TransactionTotalsCalculator.calculate(List.of(
                new DailySum("EUR", JAN_1, amount("-120.50"), amount("4000")),
                new DailySum("EUR", FEB_1, amount("-30"), BigDecimal.ZERO)), CONVERTER, "EUR");

        assertThat(totals.getDebit()).isEqualByComparingTo("150.50");
        assertThat(totals.getCredit()).isEqualByComparingTo("4000");
    }

    @Test
    void convertsEachDayWithItsExchangeRate() {
        final TransactionTotalsDTO totals = TransactionTotalsCalculator.calculate(List.of(
                new DailySum("EUR", JAN_1, amount("-10"), amount("10")),
                new DailySum("USD", JAN_1, amount("-100"), amount("200")),
                new DailySum("USD", FEB_1.plusDays(3), amount("-100"), BigDecimal.ZERO)),
                CONVERTER, "EUR");

        assertThat(totals.getDebit()).isEqualByComparingTo("140");
        assertThat(totals.getCredit()).isEqualByComparingTo("110");
    }

    @Test
    void failsWithoutExchangeRate() {
        final List<DailySum> sums =
                List.of(new DailySum("CHF", JAN_1, amount("-10"), BigDecimal.ZERO));

        assertThatThrownBy(() -> TransactionTotalsCalculator.calculate(sums, CONVERTER, "EUR"))
                .isInstanceOf(MissingExchangeRateException.class);
    }
}
