package com.cycrilabs.vuestra.persons.api.organizations.entity;

/**
 * Exception thrown when the current person lacks the role within an organization required for an
 * operation, or when no person is connected to the login at all. Persons that are not employed by
 * the organization get a {@link com.cycrilabs.vuestra.service.api.exception.DataNotFoundException}
 * instead, so that the existence of the organization is not revealed.
 */
public class OrganizationAccessDeniedException extends RuntimeException {
    public OrganizationAccessDeniedException(final String message) {
        super(message);
    }
}
