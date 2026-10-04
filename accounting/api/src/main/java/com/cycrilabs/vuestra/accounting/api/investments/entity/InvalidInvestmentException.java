package com.cycrilabs.vuestra.accounting.api.investments.entity;

/**
 * Exception thrown when a security or trade operation violates a domain rule.
 */
public class InvalidInvestmentException extends RuntimeException {
    public InvalidInvestmentException(final String message) {
        super(message);
    }
}
