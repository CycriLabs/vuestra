package com.cycrilabs.vuestra.persons.api.organizations.entity;

/**
 * Whether an employee can log in, derived from the email and first login of the person.
 */
public enum LoginStatus {
    /**
     * The person logged in at least once.
     */
    CONNECTED,
    /**
     * The person has an email but never logged in; the first login connects the person.
     */
    NOT_CONNECTED,
    /**
     * The person has no email and cannot log in.
     */
    NO_EMAIL
}
