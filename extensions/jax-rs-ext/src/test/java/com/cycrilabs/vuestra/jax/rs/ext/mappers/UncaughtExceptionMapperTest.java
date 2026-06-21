package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;

import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;

class UncaughtExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends AbstractExceptionMapper<?>> getMapper() {
        return UncaughtExceptionMapper.class;
    }

    @Test
    void testMapper() {
        try (final Response result = exceptionHandler.handleException(httpRequest,
                new RuntimeException("Error"))) {
            assertThat(result).hasApiError(Response.Status.INTERNAL_SERVER_ERROR, "Error");
        }
    }
}
