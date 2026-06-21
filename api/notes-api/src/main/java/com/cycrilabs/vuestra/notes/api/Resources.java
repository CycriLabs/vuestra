package com.cycrilabs.vuestra.notes.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesResource;

@Path("/")
public interface Resources {
    @Path("notes")
    NotesResource notes();
}
