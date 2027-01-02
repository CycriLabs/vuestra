package com.cycrilabs.vuestra.nexus.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import io.quarkus.oidc.client.filter.OidcClientFilter;

@OidcClientFilter
@RegisterRestClient(baseUri = "stork://ai-nexus-server")
public interface AiNexusClient extends Resources {
}
