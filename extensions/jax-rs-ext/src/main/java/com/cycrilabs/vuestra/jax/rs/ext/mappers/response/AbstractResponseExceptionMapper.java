package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.ext.ResponseExceptionMapper;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

public abstract class AbstractResponseExceptionMapper<T extends Throwable>
        implements ResponseExceptionMapper<T> {
    @Override
    public T toThrowable(final Response response) {
        final APIErrorDTO apiError = response.readEntity(APIErrorDTO.class);
        return createException(apiError);
    }

    @Override
    public boolean handles(final int status, final MultivaluedMap<String, Object> headers) {
        return ResponseExceptionMapper.super.handles(status, headers)
                && status == getStatus().getStatusCode();
    }

    protected abstract Response.Status getStatus();

    protected abstract T createException(final APIErrorDTO apiError);
}
