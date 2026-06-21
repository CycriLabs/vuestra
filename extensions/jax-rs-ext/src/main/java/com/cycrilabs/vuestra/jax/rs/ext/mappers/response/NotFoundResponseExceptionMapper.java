package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@Provider
public class NotFoundResponseExceptionMapper
        extends AbstractResponseExceptionMapper<NotFoundException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.NOT_FOUND;
    }

    @Override
    protected NotFoundException createException(final APIErrorDTO apiError) {
        return new NotFoundException(apiError.getMessage());
    }
}
