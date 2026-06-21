package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import java.text.MessageFormat;

import jakarta.ws.rs.NotAllowedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Maps {@link NotAllowedException} caused by e.g. an unsupported HTTP method type.
 */
@Provider
public class NotAllowedExceptionMapper extends AbstractExceptionMapper<NotAllowedException> {
    @Override
    protected LogType getLogType() {
        return LogType.MESSAGE;
    }

    @Override
    public String getInfo() {
        return MessageFormat.format("The used method \"{0}\" is not allowed", request.getMethod());
    }

    @Override
    protected Response.Status getStatus() {
        return Response.Status.METHOD_NOT_ALLOWED;
    }
}
