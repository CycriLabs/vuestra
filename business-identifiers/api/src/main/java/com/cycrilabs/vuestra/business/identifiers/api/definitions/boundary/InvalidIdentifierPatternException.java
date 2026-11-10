package com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary;

/**
 * The pattern or the number format of a business identifier definition cannot generate
 * identifiers.
 */
public class InvalidIdentifierPatternException extends Exception {
    public InvalidIdentifierPatternException(final String message) {
        super(message);
    }
}
