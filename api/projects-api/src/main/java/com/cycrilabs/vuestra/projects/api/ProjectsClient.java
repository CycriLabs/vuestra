package com.cycrilabs.vuestra.projects.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://projects-server")
public interface ProjectsClient extends Resources {
}
