package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.jax.rs.ext.APIErrorDTO;

/**
 * Maps {@link BadRequestException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class BadRequestExceptionMapper extends AbstractExceptionMapper<BadRequestException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.BAD_REQUEST;
    }
}
