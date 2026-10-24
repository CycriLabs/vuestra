package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link PayloadTooLargeException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class PayloadTooLargeExceptionMapper
        extends AbstractExceptionMapper<PayloadTooLargeException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.REQUEST_ENTITY_TOO_LARGE;
    }
}
