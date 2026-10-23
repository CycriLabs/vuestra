package com.cycrilabs.vuestra.persons.api.organizations.entity;

/**
 * Exception thrown when an operation violates a domain rule of organizations, e.g. changing an
 * archived organization.
 */
public class InvalidOrganizationException extends RuntimeException {
    public InvalidOrganizationException(final String message) {
        super(message);
    }
}
