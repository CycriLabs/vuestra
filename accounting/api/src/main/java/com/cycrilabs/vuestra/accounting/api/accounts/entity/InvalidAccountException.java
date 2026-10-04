package com.cycrilabs.vuestra.accounting.api.accounts.entity;

/**
 * Exception thrown when an account operation violates a domain rule.
 */
public class InvalidAccountException extends RuntimeException {
    public InvalidAccountException(final String message) {
        super(message);
    }
}
