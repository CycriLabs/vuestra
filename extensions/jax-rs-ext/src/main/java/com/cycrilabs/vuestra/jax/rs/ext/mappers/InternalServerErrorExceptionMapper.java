package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps {@link InternalServerErrorException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class InternalServerErrorExceptionMapper extends AbstractExceptionMapper<InternalServerErrorException> {
    @Override
    protected Response.Status getStatus() {
        return Response.Status.INTERNAL_SERVER_ERROR;
    }
}
