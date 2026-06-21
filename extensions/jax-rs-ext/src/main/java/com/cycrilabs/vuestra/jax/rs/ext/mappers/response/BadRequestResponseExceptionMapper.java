package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@Provider
public class BadRequestResponseExceptionMapper
        extends AbstractResponseExceptionMapper<BadRequestException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.BAD_REQUEST;
    }

    @Override
    protected BadRequestException createException(final APIErrorDTO apiError) {
        return apiError.getDetails() != null && !apiError.getDetails().isEmpty()
               ? new ValidationException(apiError)
               : new BadRequestException(apiError.getMessage());
    }
}
