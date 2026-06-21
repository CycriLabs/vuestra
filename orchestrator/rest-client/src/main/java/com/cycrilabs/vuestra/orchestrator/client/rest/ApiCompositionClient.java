package com.cycrilabs.vuestra.orchestrator.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://api-composition-server")
public interface ApiCompositionClient extends Resources {
}
