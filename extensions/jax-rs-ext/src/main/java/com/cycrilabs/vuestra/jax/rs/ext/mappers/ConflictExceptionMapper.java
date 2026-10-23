package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link ConflictException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class ConflictExceptionMapper extends AbstractExceptionMapper<ConflictException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.CONFLICT;
    }
}
