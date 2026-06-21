package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.NotAcceptableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@Provider
public class NotAcceptableResponseExceptionMapper
        extends AbstractResponseExceptionMapper<NotAcceptableException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.NOT_ACCEPTABLE;
    }

    @Override
    protected NotAcceptableException createException(final APIErrorDTO apiError) {
        return new NotAcceptableException(apiError.getMessage());
    }
}
