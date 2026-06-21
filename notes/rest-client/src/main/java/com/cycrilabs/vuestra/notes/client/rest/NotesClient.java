package com.cycrilabs.vuestra.notes.client.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://notes-server")
public interface NotesClient extends Resources {
}
