package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;

import jakarta.ws.rs.NotAcceptableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.junit.jupiter.api.Test;

class NotAcceptableExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return NotAcceptableExceptionMapper.class;
    }

    @Test
    void testMapper() {
        try (final Response result = exceptionHandler.handleException(httpRequest,
                new NotAcceptableException("Error"))) {
            assertThat(result).hasApiError(Response.Status.NOT_ACCEPTABLE, "Error");
        }
    }
}
