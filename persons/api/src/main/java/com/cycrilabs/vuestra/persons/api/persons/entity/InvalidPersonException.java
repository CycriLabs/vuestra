package com.cycrilabs.vuestra.persons.api.persons.entity;

/**
 * Exception thrown when an operation violates a domain rule of persons.
 */
public class InvalidPersonException extends RuntimeException {
    public InvalidPersonException(final String message) {
        super(message);
    }
}
