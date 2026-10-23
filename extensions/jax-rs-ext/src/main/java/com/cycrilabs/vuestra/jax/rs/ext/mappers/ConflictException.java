package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import java.io.Serial;

import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;

/**
 * A request conflicts with the current state of the resource (HTTP 409), e.g. the resource has
 * been changed by someone else in the meantime. JAX-RS has no exception for it.
 */
public class ConflictException extends ClientErrorException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ConflictException(final String message) {
        super(message, Response.Status.CONFLICT);
    }
}
