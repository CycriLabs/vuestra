package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.junit.jupiter.api.Test;

class InternalServerErrorExceptionMapperTest extends AbstractExceptionMapperTestBase {
    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return InternalServerErrorExceptionMapper.class;
    }

    @Test
    void hidesMessageAndLogsCause() {
        final Exception cause = new IllegalStateException("internal cause");
        final InternalServerErrorException exception =
                new InternalServerErrorException("internal message", cause);
        try (final MapperLog log = new MapperLog();
                final Response result = exceptionHandler.handleException(httpRequest, exception)) {
            assertThat(result).hasApiError(Response.Status.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred.");
            assertEquals(List.of(exception), log.exceptions());
            assertSame(cause, log.exceptions().getFirst().getCause());
        }
    }
}
