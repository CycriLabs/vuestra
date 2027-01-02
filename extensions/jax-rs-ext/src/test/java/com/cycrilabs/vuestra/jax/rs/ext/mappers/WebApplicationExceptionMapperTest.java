package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.mappers.ResponseApiErrorAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.List;

import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.RedirectionException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.jboss.resteasy.reactive.ResteasyReactiveClientProblem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

class WebApplicationExceptionMapperTest extends AbstractExceptionMapperTestBase {
    private static class RestClientException extends WebApplicationException
            implements ResteasyReactiveClientProblem {
        RestClientException(final Response response) {
            super("Error", response);
        }
    }

    private static class SpecialRestClientException extends RestClientException {
        SpecialRestClientException(final Response response) {
            super(response);
        }
    }

    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return WebApplicationExceptionMapper.class;
    }

    @ParameterizedTest
    @EnumSource(value = Response.Status.class,
            names = { "REQUEST_ENTITY_TOO_LARGE", "CONFLICT" })
    void keepsStatusAndMessageOfClientErrors(final Response.Status status) {
        try (final Response result = handle(new ClientErrorException("Error", status))) {
            assertThat(result).hasApiError(status, "Error");
        }
    }

    @Test
    void keepsStatusOfPlainWebException() {
        try (final Response result = handle(
                new WebApplicationException(Response.Status.REQUEST_ENTITY_TOO_LARGE))) {
            assertThat(result).hasApiError(Response.Status.REQUEST_ENTITY_TOO_LARGE,
                    "HTTP 413 Request Entity Too Large");
        }
    }

    @Test
    void keepsStatusCodeOutsideOfStatusEnum() {
        try (final Response result = handle(new WebApplicationException("Error", 422))) {
            assertEquals(422, result.getStatus());
            final APIErrorDTO entity = assertInstanceOf(APIErrorDTO.class, result.getEntity());
            assertEquals(422, entity.getStatusCode());
            assertEquals(Response.Status.Family.CLIENT_ERROR, entity.getFamily());
            assertEquals("Error", entity.getMessage());
        }
    }

    @Test
    void keepsHeaders() {
        final Response response = Response.status(Response.Status.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, "10")
                .build();
        try (final Response result = handle(new WebApplicationException("Error", response))) {
            assertThat(result).hasApiError(Response.Status.TOO_MANY_REQUESTS, "Error");
            assertEquals("10", result.getHeaderString(HttpHeaders.RETRY_AFTER));
        }
    }

    /**
     * The exception handler of the test base answers such exceptions itself, so the mapper is
     * called directly.
     */
    @Test
    void returnsResponseWithBodyUnchanged() {
        final APIErrorDTO entity = APIErrorDTO.builder()
                .status(Response.Status.BAD_REQUEST)
                .errorCode("CODE")
                .message("Error")
                .build();
        final Response response =
                Response.status(Response.Status.BAD_REQUEST).entity(entity).build();

        assertSame(response, new WebApplicationExceptionMapper().toResponse(
                new WebApplicationException(response)));
        assertSame(entity, response.getEntity());
    }

    @Test
    void addsNoBodyToRedirects() {
        try (final Response result = handle(new RedirectionException(
                Response.Status.SEE_OTHER, URI.create("/other")))) {
            assertEquals(Response.Status.SEE_OTHER.getStatusCode(), result.getStatus());
            assertFalse(result.hasEntity());
        }
    }

    @Test
    void hidesMessageOfServerErrors() {
        try (final Response result = handle(new ServerErrorException("jdbc:postgresql://internal",
                Response.Status.BAD_GATEWAY))) {
            assertThat(result).hasApiError(Response.Status.BAD_GATEWAY, "HTTP 502");
        }
    }

    @Test
    void logsServerErrorsWithBody() {
        final WebApplicationException exception = new WebApplicationException(
                Response.status(Response.Status.BAD_GATEWAY).entity("text").build());

        try (final MapperLog log = new MapperLog();
                final Response result = createMapper().toResponse(exception)) {
            assertSame(exception.getResponse(), result);
            assertEquals(List.of(exception), log.exceptions());
        }
    }

    @Test
    void logsRestClientExceptions() {
        final RestClientException exception =
                new RestClientException(Response.status(Response.Status.NOT_FOUND).build());

        try (final MapperLog log = new MapperLog(); final Response result = handle(exception)) {
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                    result.getStatus());
            assertEquals(List.of(exception), log.exceptions());
        }
    }

    @Test
    void answersRestClientExceptionsWithInternalServerError() {
        final Response response = Response.status(Response.Status.NOT_FOUND).build();
        try (final Response result = handle(new RestClientException(response))) {
            assertThat(result).hasApiError(Response.Status.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred.");
        }
        try (final Response result = handle(new SpecialRestClientException(response))) {
            assertThat(result).hasApiError(Response.Status.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred.");
        }
    }

    @Test
    void hidesBodyOfRestClientExceptions() {
        final Response response =
                Response.status(Response.Status.CONFLICT).entity("internal").build();

        try (final Response result = createMapper().toResponse(new RestClientException(response))) {
            assertThat(result).hasApiError(Response.Status.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred.");
        }
    }

    /**
     * The exception handler of the test base answers exceptions with a body itself, so the mapper
     * is called directly.
     */
    private static WebApplicationExceptionMapper createMapper() {
        final WebApplicationExceptionMapper mapper = new WebApplicationExceptionMapper();
        mapper.uriInfo = mock(UriInfo.class);
        when(mapper.uriInfo.getRequestUri()).thenReturn(URI.create("/projects"));
        mapper.request = mock(Request.class);
        mapper.httpHeaders = mock(HttpHeaders.class);
        return mapper;
    }

    private Response handle(final WebApplicationException exception) {
        return exceptionHandler.handleException(httpRequest, exception);
    }
}
