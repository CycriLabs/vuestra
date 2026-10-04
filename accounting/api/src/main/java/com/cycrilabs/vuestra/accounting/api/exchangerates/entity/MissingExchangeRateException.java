package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import java.time.LocalDate;

/**
 * Exception thrown when an amount cannot be converted because no exchange rate is known.
 */
public class MissingExchangeRateException extends RuntimeException {
    public MissingExchangeRateException(final String fromCurrency, final String toCurrency,
            final LocalDate date) {
        super("No exchange rate from " + fromCurrency + " to " + toCurrency + " on or before "
                + date);
    }
}
