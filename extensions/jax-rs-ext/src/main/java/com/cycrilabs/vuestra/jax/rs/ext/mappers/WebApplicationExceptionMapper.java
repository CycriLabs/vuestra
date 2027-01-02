package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.util.Arrays;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Maps every {@link WebApplicationException} without a mapper for its own class to an
 * {@link APIErrorDTO} entity with the HTTP status of the exception.
 * <p>
 * Exceptions of the REST client extend {@link WebApplicationException} as well. The status of a
 * called service must not reach the caller, so they are handled like any other unexpected exception.
 */
@Provider
public class WebApplicationExceptionMapper extends AbstractExceptionMapper<WebApplicationException> {
    /**
     * Interface that Quarkus uses to mark exceptions of the REST client. It is compared by name,
     * because this module does not depend on Quarkus REST.
     */
    private static final String REST_CLIENT_PROBLEM =
            "org.jboss.resteasy.reactive.ResteasyReactiveClientProblem";

    @Override
    public Response toResponse(final WebApplicationException exception) {
        if (isRestClientProblem(exception.getClass())) {
            return super.toResponse(exception);
        }
        final Response response = exception.getResponse();
        if (isServerError(response)) {
            logException(exception);
        }
        // informational, successful and redirecting responses are no errors and get no error body
        if (response.hasEntity()
                || response.getStatus() < Response.Status.BAD_REQUEST.getStatusCode()) {
            return response;
        }
        // keeps the headers, e.g. Allow or Retry-After
        return Response.fromResponse(response)
                .entity(buildEntity(exception, response.getStatusInfo()))
                .type(JSON_UTF8_TYPE)
                .build();
    }

    private APIErrorDTO buildEntity(final WebApplicationException exception,
            final Response.StatusType status) {
        return APIErrorDTO.builder()
                .message(getMessage(exception))
                .status(status)
                .build();
    }

    /**
     * The message of a server error is written for the log and can contain internals.
     */
    @Override
    protected String getMessage(final WebApplicationException exception) {
        if (isRestClientProblem(exception.getClass())) {
            return UNEXPECTED_ERROR_MESSAGE;
        }
        return isServerError(exception.getResponse())
               ? "HTTP " + exception.getResponse().getStatus()
               : super.getMessage(exception);
    }

    private static boolean isServerError(final Response response) {
        return response.getStatus() >= Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
    }

    /**
     * Whether exceptions of the class report a failed call of the REST client.
     */
    public static boolean isRestClientProblem(final Class<?> exceptionClass) {
        for (Class<?> c = exceptionClass; c != null; c = c.getSuperclass()) {
            if (Arrays.stream(c.getInterfaces())
                    .anyMatch(i -> REST_CLIENT_PROBLEM.equals(i.getName()))) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected LogType getLogType() {
        return LogType.DETAIL;
    }

    @Override
    public String getInfo() {
        return "Uncaught web exception";
    }

    /**
     * Status for exceptions of the REST client; all others keep their own.
     */
    @Override
    protected Response.Status getStatus() {
        return Response.Status.INTERNAL_SERVER_ERROR;
    }
}
