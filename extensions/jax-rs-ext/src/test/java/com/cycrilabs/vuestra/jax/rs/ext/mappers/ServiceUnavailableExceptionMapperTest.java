package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;

import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.junit.jupiter.api.Test;

class ServiceUnavailableExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return ServiceUnavailableExceptionMapper.class;
    }

    @Test
    void testMapper() {
        try (final Response result = exceptionHandler.handleException(httpRequest,
                new ServiceUnavailableException("Error"))) {
            assertThat(result).hasApiError(Response.Status.SERVICE_UNAVAILABLE, "Error");
        }
    }
}
