package com.cycrilabs.vuestra.accounting.api.categories.entity;

/**
 * Exception thrown when a category operation violates a domain rule.
 */
public class InvalidCategoryException extends RuntimeException {
    public InvalidCategoryException(final String message) {
        super(message);
    }
}
