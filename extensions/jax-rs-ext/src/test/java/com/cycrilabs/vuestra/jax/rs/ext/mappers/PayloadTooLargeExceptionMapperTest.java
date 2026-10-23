package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.junit.jupiter.api.Test;

class PayloadTooLargeExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return PayloadTooLargeExceptionMapper.class;
    }

    @Test
    void testMapper() {
        try (final Response result = exceptionHandler.handleException(httpRequest,
                new PayloadTooLargeException("Error"))) {
            assertThat(result).hasApiError(Response.Status.REQUEST_ENTITY_TOO_LARGE, "Error");
        }
    }
}
