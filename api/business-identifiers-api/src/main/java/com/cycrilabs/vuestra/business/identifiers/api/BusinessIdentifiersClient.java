package com.cycrilabs.vuestra.business.identifiers.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://business-identifiers-server")
public interface BusinessIdentifiersClient extends Resources {
}
