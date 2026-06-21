package com.cycrilabs.vuestra.comments.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://comments-server")
public interface CommentsClient extends Resources {
}
