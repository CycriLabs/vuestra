package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.logging.Level;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;

import lombok.extern.java.Log;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Basic exception mapper that logs the exception and returns a {@link APIErrorDTO} entity.
 *
 * @param <T> the exception type
 */
@Log
public abstract class AbstractExceptionMapper<T extends Throwable> implements ExceptionMapper<T> {
    /**
     * Message for errors that nobody expected. Their own message is written for developers and can
     * contain internals, such as a statement of the database, so it is only logged.
     */
    protected static final String UNEXPECTED_ERROR_MESSAGE = "An unexpected error occurred.";

    /**
     * Specifies whether to log and what amount of into to the servers log.
     */
    protected enum LogType {
        /**
         * Log nothing at all.
         */
        NONE,
        /**
         * Only log the message itself.
         */
        MESSAGE,
        /**
         * Log the message and all details (e.g. exception stacktrace).
         */
        DETAIL
    }

    @Context
    Request request;
    @Context
    UriInfo uriInfo;
    @Context
    HttpHeaders httpHeaders;

    /**
     * Builds the {@link APIErrorDTO} entity based on the given exception.
     *
     * @param exception exception to map
     * @return exception mapped to {@link APIErrorDTO} within a {@link Response}
     */
    @Override
    public Response toResponse(final T exception) {
        logException(exception);
        return buildResponse(buildEntity(exception));
    }

    /**
     * Logs the message and the exception details depending on the configured {@link LogType}.
     *
     * @param exception mapped exception
     */
    protected void logException(final T exception) {
        switch (getLogType()) {
            case MESSAGE -> log.severe(createMetaMessage());
            case DETAIL -> log.log(Level.SEVERE, createMetaMessage(), exception);
            case NONE -> {
                // do nothing
            }
        }
    }

    /**
     * Creates a message that contains the request method, the request path and the request headers.
     *
     * @return message with meta information about the request
     */
    private String createMetaMessage() {
        final String path = uriInfo.getRequestUri().toString();
        final String method = request.getMethod();
        final String acceptHeader =
                Optional.ofNullable(httpHeaders.getHeaderString(HttpHeaders.ACCEPT))
                        .orElse("n/a");
        final String contentTypeHeader =
                Optional.ofNullable(httpHeaders.getHeaderString(HttpHeaders.CONTENT_TYPE))
                        .orElse("n/a");
        return MessageFormat.format("{0}: {1} ({2}) [Content-Type: {3}; Accept: {4}]", getInfo(),
                path, method, contentTypeHeader, acceptHeader);
    }

    /**
     * Specifies whether to log and what amount of into to the servers log.
     *
     * @return log type
     */
    protected LogType getLogType() {
        return LogType.NONE;
    }

    /**
     * Returns a short info message that describes the exception.
     *
     * @return info message
     */
    protected String getInfo() {
        return "Info";
    }

    /**
     * Builds the {@link APIErrorDTO} entity based on the given exception.
     *
     * @param exception exception to map
     * @return exception mapped to {@link APIErrorDTO}
     */
    protected APIErrorDTO buildEntity(final T exception) {
        return APIErrorDTO.builder()
                .message(getMessage(exception))
                .status(getStatus())
                .build();
    }

    /**
     * Builds the {@link Response} based on the given entity.
     *
     * @param entity entity to return
     * @return response with the given entity
     */
    protected Response buildResponse(final Object entity) {
        return Response
                .status(getStatus())
                .entity(entity)
                .type(JSON_UTF8_TYPE)
                .build();
    }

    /**
     * Returns the message of the exception.
     *
     * @param exception the exception to get the message from
     * @return the message of the exception
     */
    protected String getMessage(final T exception) {
        return exception.getMessage();
    }

    /**
     * Returns the HTTP status code for the response.
     *
     * @return HTTP status code
     */
    protected abstract Response.Status getStatus();
}
