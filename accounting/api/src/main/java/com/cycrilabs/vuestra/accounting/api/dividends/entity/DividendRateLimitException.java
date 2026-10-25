package com.cycrilabs.vuestra.accounting.api.dividends.entity;

/**
 * Exception thrown when the dividend data provider rejects a request because the request quota is
 * exhausted; further requests are expected to be rejected as well for a while.
 */
public class DividendRateLimitException extends DividendDataUnavailableException {
    public DividendRateLimitException(final String message) {
        super(message);
    }
}
