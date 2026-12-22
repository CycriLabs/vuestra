package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;

class AccessDeniedExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return AccessDeniedExceptionMapper.class;
    }

    @Test
    void testMapper() {
        try (final Response result = exceptionHandler.handleException(httpRequest,
                new AccessDeniedException("Error"))) {
            assertThat(result).hasApiError(Response.Status.FORBIDDEN, "Error");
        }
    }
}
