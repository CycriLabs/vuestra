package com.cycrilabs.vuestra.attachments.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://attachments-server")
public interface AttachmentsClient extends Resources {
}
