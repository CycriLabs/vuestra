package com.cycrilabs.vuestra.notes.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://notes-server")
public interface NotesClient extends Resources {
}
