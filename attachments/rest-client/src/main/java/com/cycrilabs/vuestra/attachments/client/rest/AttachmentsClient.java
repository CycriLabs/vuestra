package com.cycrilabs.vuestra.attachments.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import io.quarkus.oidc.client.filter.OidcClientFilter;

@OidcClientFilter
@RegisterRestClient(baseUri = "stork://attachments-server")
public interface AttachmentsClient extends Resources {
}
