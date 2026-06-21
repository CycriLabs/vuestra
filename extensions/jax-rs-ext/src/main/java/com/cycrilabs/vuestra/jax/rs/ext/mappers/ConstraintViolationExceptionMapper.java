package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;
import com.cycrilabs.vuestra.validation.mapper.ConstraintViolationMapper;

/**
 * Maps {@link ConstraintViolationException} thrown explicitly to the {@link APIErrorDTO} entity.
 */
@Provider
public class ConstraintViolationExceptionMapper
        extends AbstractExceptionMapper<ConstraintViolationException> {
    private final ConstraintViolationMapper constraintViolationMapper;

    public ConstraintViolationExceptionMapper() {
        constraintViolationMapper = new ConstraintViolationMapper();
    }

    /**
     * {@inheritDoc}
     * <p>
     * The entity is built from the {@link ConstraintViolationException} and contains the details of
     * the violations.
     */
    @Override
    protected APIErrorDTO buildEntity(final ConstraintViolationException exception) {
        return APIErrorDTO.builder()
                .details(constraintViolationMapper.map(exception.getConstraintViolations()))
                .message(exception.toString())
                .status(getStatus())
                .build();
    }

    @Override
    protected Response.Status getStatus() {
        return Response.Status.BAD_REQUEST;
    }
}
