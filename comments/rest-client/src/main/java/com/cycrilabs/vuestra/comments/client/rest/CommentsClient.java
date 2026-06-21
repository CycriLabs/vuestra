package com.cycrilabs.vuestra.comments.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://comments-server")
public interface CommentsClient extends Resources {
}
