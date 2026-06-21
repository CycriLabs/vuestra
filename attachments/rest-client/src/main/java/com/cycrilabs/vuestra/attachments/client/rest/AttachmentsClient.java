package com.cycrilabs.vuestra.attachments.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://attachments-server")
public interface AttachmentsClient extends Resources {
}
