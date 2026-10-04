package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter.Rate;

class CurrencyConverterTest {
    private static final LocalDate JAN = LocalDate.of(2026, 1, 1);
    private static final LocalDate FEB = LocalDate.of(2026, 2, 1);

    private final CurrencyConverter converter = CurrencyConverter.of(List.of(
            new Rate("USD", "EUR", JAN, new BigDecimal("0.90")),
            new Rate("USD", "EUR", FEB, new BigDecimal("0.95"))));

    @Test
    void usesTheLatestRateOnOrBeforeTheDate() {
        assertThat(converter.convert(new BigDecimal("100"), "USD", "EUR", JAN.plusDays(10)))
                .isEqualByComparingTo("90");
        assertThat(converter.convert(new BigDecimal("100"), "USD", "EUR", FEB))
                .isEqualByComparingTo("95");
    }

    @Test
    void usesTheInverseRateOfTheOppositePair() {
        assertThat(converter.convert(new BigDecimal("90"), "EUR", "USD", JAN))
                .isEqualByComparingTo("100");
    }

    @Test
    void keepsAmountsInTheSameCurrency() {
        assertThat(converter.convert(new BigDecimal("12.34"), "EUR", "EUR", JAN.minusYears(1)))
                .isEqualByComparingTo("12.34");
    }

    @Test
    void failsWithoutRate() {
        assertThatThrownBy(() -> converter.convert(BigDecimal.ONE, "USD", "EUR",
                JAN.minusDays(1)))
                .isInstanceOf(MissingExchangeRateException.class);
        assertThatThrownBy(() -> converter.convert(BigDecimal.ONE, "CHF", "EUR", FEB))
                .isInstanceOf(MissingExchangeRateException.class);
    }
}
