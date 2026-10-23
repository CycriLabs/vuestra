package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import java.io.Serial;

import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;

/**
 * The request entity exceeds a size limit (HTTP 413), e.g. an uploaded file is too large.
 * JAX-RS has no exception for it.
 */
public class PayloadTooLargeException extends ClientErrorException {
    @Serial
    private static final long serialVersionUID = 1L;

    public PayloadTooLargeException(final String message) {
        super(message, Response.Status.REQUEST_ENTITY_TOO_LARGE);
    }
}
