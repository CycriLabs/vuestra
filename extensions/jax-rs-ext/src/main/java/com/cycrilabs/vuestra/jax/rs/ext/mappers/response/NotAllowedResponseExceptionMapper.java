package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.NotAllowedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@Provider
public class NotAllowedResponseExceptionMapper
        extends AbstractResponseExceptionMapper<NotAllowedException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.METHOD_NOT_ALLOWED;
    }

    @Override
    protected NotAllowedException createException(final APIErrorDTO apiError) {
        return new NotAllowedException(apiError.getMessage());
    }
}
