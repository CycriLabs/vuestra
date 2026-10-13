package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link ServiceUnavailableException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class ServiceUnavailableExceptionMapper
        extends AbstractExceptionMapper<ServiceUnavailableException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.SERVICE_UNAVAILABLE;
    }
}
