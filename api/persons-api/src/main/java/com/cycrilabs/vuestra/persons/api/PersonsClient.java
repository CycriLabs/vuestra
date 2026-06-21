package com.cycrilabs.vuestra.persons.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://persons-server")
public interface PersonsClient extends Resources {
}
