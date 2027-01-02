package com.cycrilabs.vuestra.accounting.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import io.quarkus.oidc.client.filter.OidcClientFilter;

@OidcClientFilter
@RegisterRestClient(baseUri = "stork://accounting-server")
public interface AccountingClient extends Resources {
}
