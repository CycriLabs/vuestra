package com.cycrilabs.vuestra.accounting.api.shared.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Amount in a specific currency. Arithmetic is only allowed between amounts of the same currency;
 * use {@link #convert(Currency, BigDecimal)} to change the currency first.
 * <p>
 * The sign follows the convention documented in {@link MoneyDirection}.
 */
public record Money(BigDecimal amount, Currency currency) {
    /**
     * Number of decimal places persisted for amounts (columns are {@code NUMERIC(19, 4)}).
     */
    public static final int SCALE = 4;

    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
    }

    public static Money of(final BigDecimal amount, final String currencyCode) {
        return new Money(amount, Currency.getInstance(currencyCode));
    }

    public static Money zero(final Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(final Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(final Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    /**
     * Converts this amount into the target currency using the given exchange rate
     * ({@code 1 this.currency = rate target}). The result is rounded half-even to {@link #SCALE}.
     */
    public Money convert(final Currency target, final BigDecimal rate) {
        Objects.requireNonNull(rate, "rate");
        if (currency.equals(target)) {
            return this;
        }
        return new Money(amount.multiply(rate).setScale(SCALE, RoundingMode.HALF_EVEN), target);
    }

    private void requireSameCurrency(final Money other) {
        if (!currency.equals(other.currency)) {
            throw new CurrencyMismatchException(currency, other.currency);
        }
    }

    /**
     * Compares amounts numerically, so {@code 1.0 EUR} equals {@code 1.0000 EUR}.
     */
    @Override
    public boolean equals(final Object o) {
        return o instanceof final Money other
                && currency.equals(other.currency)
                && amount.compareTo(other.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency.getCurrencyCode();
    }
}
