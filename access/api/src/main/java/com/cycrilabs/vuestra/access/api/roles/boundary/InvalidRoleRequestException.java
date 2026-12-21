package com.cycrilabs.vuestra.access.api.roles.boundary;

import java.io.Serial;

/**
 * A role change that breaks a rule, e.g. deleting a system role or removing the last
 * administrator. The message is meant for the user.
 */
public class InvalidRoleRequestException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidRoleRequestException(final String message) {
        super(message);
    }
}
