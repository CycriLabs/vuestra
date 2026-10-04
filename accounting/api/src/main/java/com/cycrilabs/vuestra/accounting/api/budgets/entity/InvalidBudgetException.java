package com.cycrilabs.vuestra.accounting.api.budgets.entity;

/**
 * Exception thrown when a budget operation violates a domain rule.
 */
public class InvalidBudgetException extends RuntimeException {
    public InvalidBudgetException(final String message) {
        super(message);
    }
}
