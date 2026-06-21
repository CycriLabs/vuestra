package com.cycrilabs.vuestra.notes.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.notes.client.rest.notes.boundary.NotesResource;

@Path("/")
public interface Resources {
    @Path("notes")
    NotesResource notes();
}
