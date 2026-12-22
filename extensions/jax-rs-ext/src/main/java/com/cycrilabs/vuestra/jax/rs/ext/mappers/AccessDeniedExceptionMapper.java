package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link AccessDeniedException} to the {@link APIErrorDTO} entity with 403 Forbidden.
 */
@Provider
public class AccessDeniedExceptionMapper extends AbstractExceptionMapper<AccessDeniedException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.FORBIDDEN;
    }
}
