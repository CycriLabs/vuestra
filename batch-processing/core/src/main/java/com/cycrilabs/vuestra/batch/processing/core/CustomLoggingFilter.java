package com.cycrilabs.vuestra.batch.processing.core;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.ext.Provider;

import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestContext;
import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestFilter;

import io.quarkus.logging.Log;

@Provider
@Priority(Priorities.USER)
public class CustomLoggingFilter implements ResteasyReactiveClientRequestFilter {
    @Override
    public void filter(final ResteasyReactiveClientRequestContext requestContext) {
        Log.infof("Resolved address by Stork: %s", requestContext.getUri().toString());
    }
}
