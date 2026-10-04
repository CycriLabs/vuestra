package com.cycrilabs.vuestra.accounting.api.valuations.entity;

/**
 * Exception thrown when a valuation operation violates a domain rule.
 */
public class InvalidValuationException extends RuntimeException {
    public InvalidValuationException(final String message) {
        super(message);
    }
}
