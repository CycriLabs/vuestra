package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.NotAcceptableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Maps {@link NotAcceptableException} caused by e.g. an unsupported Accept-Header.
 */
@Provider
public class NotAcceptableExceptionMapper extends AbstractExceptionMapper<NotAcceptableException> {
    @Override
    protected LogType getLogType() {
        return LogType.MESSAGE;
    }

    @Override
    public String getInfo() {
        return "The request is not acceptable";
    }

    @Override
    protected Response.Status getStatus() {
        return Response.Status.NOT_ACCEPTABLE;
    }
}
