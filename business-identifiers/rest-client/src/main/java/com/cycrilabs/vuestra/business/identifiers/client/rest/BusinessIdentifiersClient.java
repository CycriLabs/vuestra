package com.cycrilabs.vuestra.business.identifiers.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import io.quarkus.oidc.client.filter.OidcClientFilter;

@OidcClientFilter
@RegisterRestClient(baseUri = "stork://business-identifiers-server")
public interface BusinessIdentifiersClient extends Resources {
}
