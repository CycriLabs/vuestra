package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

/**
 * Exception thrown when an {@link ExchangeRateProvider} cannot be reached or answers with an
 * invalid response.
 */
public class ExchangeRateProviderException extends RuntimeException {
    public ExchangeRateProviderException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
