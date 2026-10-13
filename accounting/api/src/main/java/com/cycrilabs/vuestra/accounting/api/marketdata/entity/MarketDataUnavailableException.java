package com.cycrilabs.vuestra.accounting.api.marketdata.entity;

/**
 * Exception thrown when no market data provider is configured or the provider cannot be reached.
 */
public class MarketDataUnavailableException extends RuntimeException {
    public MarketDataUnavailableException(final String message) {
        super(message);
    }

    public MarketDataUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
