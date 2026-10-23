package com.cycrilabs.vuestra.persons.api.organizations.entity;

/**
 * Exception thrown when an employment violates a domain rule.
 */
public class InvalidEmploymentException extends RuntimeException {
    public InvalidEmploymentException(final String message) {
        super(message);
    }
}
