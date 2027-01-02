package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;

class UncaughtExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends AbstractExceptionMapper<?>> getMapper() {
        return UncaughtExceptionMapper.class;
    }

    @Test
    void hidesMessage() {
        final RuntimeException exception =
                new RuntimeException("could not execute statement [insert into internal]");
        try (final MapperLog log = new MapperLog();
                final Response result = exceptionHandler.handleException(httpRequest, exception)) {
            assertThat(result).hasApiError(Response.Status.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred.");
            assertEquals(List.of(exception), log.exceptions());
        }
    }
}
