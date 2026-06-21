package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link NotFoundException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class NotFoundExceptionMapper extends AbstractExceptionMapper<NotFoundException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.NOT_FOUND;
    }
}
