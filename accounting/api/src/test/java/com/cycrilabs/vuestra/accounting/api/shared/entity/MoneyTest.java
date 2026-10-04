package com.cycrilabs.vuestra.accounting.api.shared.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.Test;

class MoneyTest {
    private static Money eur(final String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }

    private static Money usd(final String amount) {
        return Money.of(new BigDecimal(amount), "USD");
    }

    @Test
    void addsAmountsOfSameCurrency() {
        assertThat(eur("100").plus(eur("50"))).isEqualTo(eur("150"));
        assertThat(eur("100").minus(eur("150"))).isEqualTo(eur("-50"));
    }

    @Test
    void rejectsArithmeticAcrossCurrencies() {
        assertThatThrownBy(() -> eur("100").plus(usd("50")))
                .isInstanceOf(CurrencyMismatchException.class);
        assertThatThrownBy(() -> eur("100").minus(usd("50")))
                .isInstanceOf(CurrencyMismatchException.class);
    }

    @Test
    void comparesAmountsNumerically() {
        assertThat(eur("1.0")).isEqualTo(eur("1.0000")).hasSameHashCodeAs(eur("1.0000"));
        assertThat(eur("1")).isNotEqualTo(usd("1"));
    }

    @Test
    void convertsWithHalfEvenRounding() {
        final Money converted = eur("10").convert(Currency.getInstance("USD"),
                new BigDecimal("1.123456"));
        assertThat(converted).isEqualTo(usd("11.2346"));
        assertThat(converted.amount().scale()).isEqualTo(Money.SCALE);

        assertThat(eur("0.00005").convert(Currency.getInstance("USD"), BigDecimal.ONE))
                .isEqualTo(usd("0.0000"));
    }

    @Test
    void conversionIntoSameCurrencyIsIdentity() {
        assertThat(eur("10").convert(Currency.getInstance("EUR"), new BigDecimal("2")))
                .isEqualTo(eur("10"));
    }

    @Test
    void negatesAndDetectsDirection() {
        assertThat(eur("12").negate()).isEqualTo(eur("-12"));
        assertThat(MoneyDirection.isInflow(eur("12"))).isTrue();
        assertThat(MoneyDirection.isOutflow(eur("-12"))).isTrue();
        assertThat(MoneyDirection.isInflow(eur("0"))).isFalse();
        assertThat(MoneyDirection.isOutflow(eur("0"))).isFalse();
    }
}
