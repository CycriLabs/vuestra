package com.cycrilabs.vuestra.acl.ext.control;

/**
 * The access to save for an entity breaks a rule, e.g. contains a person twice. Answered with
 * 400; the message is meant for the user.
 */
public class InvalidAccessException extends RuntimeException {
    public InvalidAccessException(final String message) {
        super(message);
    }
}
