package com.cycrilabs.vuestra.blog.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://blog-server")
public interface BlogClient extends Resources {
}
