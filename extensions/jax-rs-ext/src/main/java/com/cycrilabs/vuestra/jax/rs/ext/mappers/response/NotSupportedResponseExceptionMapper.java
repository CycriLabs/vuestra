package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@Provider
public class NotSupportedResponseExceptionMapper
        extends AbstractResponseExceptionMapper<NotSupportedException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.UNSUPPORTED_MEDIA_TYPE;
    }

    @Override
    protected NotSupportedException createException(final APIErrorDTO apiError) {
        return new NotSupportedException(apiError.getMessage());
    }
}
