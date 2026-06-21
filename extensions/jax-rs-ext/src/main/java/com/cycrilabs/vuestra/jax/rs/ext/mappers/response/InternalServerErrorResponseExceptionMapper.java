package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@Provider
public class InternalServerErrorResponseExceptionMapper
        extends AbstractResponseExceptionMapper<InternalServerErrorException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.INTERNAL_SERVER_ERROR;
    }

    @Override
    protected InternalServerErrorException createException(final APIErrorDTO apiError) {
        return new InternalServerErrorException(apiError.getMessage());
    }
}
