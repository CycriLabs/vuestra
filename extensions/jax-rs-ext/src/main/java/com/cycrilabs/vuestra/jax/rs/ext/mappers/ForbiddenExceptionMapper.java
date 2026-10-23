package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link ForbiddenException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class ForbiddenExceptionMapper extends AbstractExceptionMapper<ForbiddenException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.FORBIDDEN;
    }
}
