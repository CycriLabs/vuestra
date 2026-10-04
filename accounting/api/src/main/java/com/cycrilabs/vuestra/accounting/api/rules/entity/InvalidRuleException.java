package com.cycrilabs.vuestra.accounting.api.rules.entity;

/**
 * Exception thrown when a rule definition is invalid.
 */
public class InvalidRuleException extends RuntimeException {
    public InvalidRuleException(final String message) {
        super(message);
    }
}
