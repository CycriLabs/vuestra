package com.cycrilabs.vuestra.accounting.api.earnings.entity;

/**
 * Exception thrown when the earnings data provider rejects a request because the request quota
 * is exhausted; further requests are expected to be rejected as well for a while.
 */
public class EarningsRateLimitException extends EarningsDataUnavailableException {
    public EarningsRateLimitException(final String message) {
        super(message);
    }
}
