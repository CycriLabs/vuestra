package com.cycrilabs.vuestra.timelogs.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import io.quarkus.oidc.client.filter.OidcClientFilter;

@OidcClientFilter
@RegisterRestClient(baseUri = "stork://time-logs-server")
public interface TimeLogsClient extends Resources {
}
