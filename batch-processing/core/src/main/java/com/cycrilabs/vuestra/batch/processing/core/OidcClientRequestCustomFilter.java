package com.cycrilabs.vuestra.batch.processing.core;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;

import io.quarkus.oidc.client.Tokens;

/**
 * A client request filter that adds the access token to the request headers. This is needed for
 * scheduled jobs that need to access protected resources. After e.g. an authenticated user
 * triggers a job, the job will run in a separate thread and the access token will not be available
 * in the context of the job.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class OidcClientRequestCustomFilter implements ClientRequestFilter {
    @Inject
    Tokens tokens;

    @Override
    public void filter(final ClientRequestContext requestContext) {
        requestContext.getHeaders()
                .add(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.getAccessToken());
    }
}
