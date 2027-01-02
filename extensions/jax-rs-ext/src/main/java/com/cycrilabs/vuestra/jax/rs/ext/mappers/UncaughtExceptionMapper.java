package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import lombok.extern.java.Log;

/**
 * Maps all exceptions that are not caught by any other exception mappers to an internal server error payload.
 */
@Log
@Provider
public class UncaughtExceptionMapper extends AbstractExceptionMapper<Exception> {
    @Override
    protected LogType getLogType() {
        return LogType.DETAIL;
    }

    @Override
    public String getInfo() {
        return "Uncaught exception";
    }

    /**
     * The message of the exception is only logged.
     */
    @Override
    protected String getMessage(final Exception exception) {
        return UNEXPECTED_ERROR_MESSAGE;
    }

    @Override
    protected Response.Status getStatus() {
        return Response.Status.INTERNAL_SERVER_ERROR;
    }
}
