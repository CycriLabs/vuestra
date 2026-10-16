package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

/**
 * Exception thrown when the exchange-rate synchronization is disabled or no provider with the
 * configured id exists.
 */
public class ExchangeRateSyncUnavailableException extends RuntimeException {
    public ExchangeRateSyncUnavailableException(final String message) {
        super(message);
    }
}
