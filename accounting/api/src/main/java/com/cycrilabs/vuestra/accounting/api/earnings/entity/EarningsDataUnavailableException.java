package com.cycrilabs.vuestra.accounting.api.earnings.entity;

/**
 * Exception thrown when no earnings data provider is configured or the provider cannot be reached
 * or answers with invalid data.
 */
public class EarningsDataUnavailableException extends RuntimeException {
    public EarningsDataUnavailableException(final String message) {
        super(message);
    }

    public EarningsDataUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
