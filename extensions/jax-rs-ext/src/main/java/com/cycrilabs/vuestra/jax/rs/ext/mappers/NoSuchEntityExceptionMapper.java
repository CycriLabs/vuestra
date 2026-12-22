package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link NoSuchEntityException} to the {@link APIErrorDTO} entity with 404 Not Found.
 */
@Provider
public class NoSuchEntityExceptionMapper extends AbstractExceptionMapper<NoSuchEntityException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.NOT_FOUND;
    }
}
