package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

/**
 * Exception thrown when an exchange rate operation violates a domain rule.
 */
public class InvalidExchangeRateException extends RuntimeException {
    public InvalidExchangeRateException(final String message) {
        super(message);
    }
}
