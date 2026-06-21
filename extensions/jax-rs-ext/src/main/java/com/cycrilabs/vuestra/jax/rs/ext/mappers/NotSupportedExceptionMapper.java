package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Maps {@link NotSupportedException} caused by e.g. an unsupported Content-Type-Header.
 */
@Provider
public class NotSupportedExceptionMapper extends AbstractExceptionMapper<NotSupportedException> {
    @Override
    protected LogType getLogType() {
        return LogType.MESSAGE;
    }

    @Override
    public String getInfo() {
        return "The used media type is not supported";
    }

    @Override
    protected Response.Status getStatus() {
        return Response.Status.UNSUPPORTED_MEDIA_TYPE;
    }
}
