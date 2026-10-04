package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.shared.entity.Money;

/**
 * Converts amounts between currencies with historical exchange rates. A rate is valid from its
 * date on until the next rate of the same pair; if only the opposite pair is known, its inverse
 * is used.
 */
public final class CurrencyConverter {
    /**
     * A known exchange rate: {@code 1 from = rate to} from the date on.
     */
    public record Rate(String from, String to, LocalDate date, BigDecimal rate) {
    }

    private final Map<String, NavigableMap<LocalDate, BigDecimal>> rates = new HashMap<>();

    private CurrencyConverter(final List<Rate> rates) {
        for (final Rate rate : rates) {
            this.rates.computeIfAbsent(key(rate.from(), rate.to()), pair -> new TreeMap<>())
                    .put(rate.date(), rate.rate());
        }
    }

    public static CurrencyConverter of(final List<Rate> rates) {
        return new CurrencyConverter(rates);
    }

    /**
     * Returns the rate for {@code 1 from = rate to} at the given date.
     *
     * @throws MissingExchangeRateException if no rate is valid at the date
     */
    public BigDecimal rate(final String from, final String to, final LocalDate date) {
        if (from.equals(to)) {
            return BigDecimal.ONE;
        }
        final Map.Entry<LocalDate, BigDecimal> direct = floor(from, to, date);
        if (direct != null) {
            return direct.getValue();
        }
        final Map.Entry<LocalDate, BigDecimal> inverse = floor(to, from, date);
        if (inverse != null) {
            return BigDecimal.ONE.divide(inverse.getValue(), MathContext.DECIMAL64);
        }
        throw new MissingExchangeRateException(from, to, date);
    }

    /**
     * Converts the amount with the rate valid at the given date; rounded half-even to
     * {@link Money#SCALE} decimal places.
     *
     * @throws MissingExchangeRateException if no rate is valid at the date
     */
    public BigDecimal convert(final BigDecimal amount, final String from, final String to,
            final LocalDate date) {
        if (from.equals(to)) {
            return amount;
        }
        return Money.of(amount, from)
                .convert(Currency.getInstance(to), rate(from, to, date))
                .amount();
    }

    private Map.Entry<LocalDate, BigDecimal> floor(final String from, final String to,
            final LocalDate date) {
        final NavigableMap<LocalDate, BigDecimal> pair = rates.get(key(from, to));
        return pair == null ? null : pair.floorEntry(date);
    }

    private static String key(final String from, final String to) {
        return from + "/" + to;
    }
}
