package com.cycrilabs.vuestra.nexus.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://ai-nexus-server")
public interface AiNexusClient extends Resources {
}
