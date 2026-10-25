package com.cycrilabs.vuestra.accounting.api.dividends.entity;

/**
 * Exception thrown when no dividend data provider is configured or the provider cannot be
 * reached or answers with invalid data.
 */
public class DividendDataUnavailableException extends RuntimeException {
    public DividendDataUnavailableException(final String message) {
        super(message);
    }

    public DividendDataUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
