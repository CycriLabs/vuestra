package com.cycrilabs.vuestra.notes.client.rest.notes.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteExpiryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

import io.smallrye.common.constraint.NotNull;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotesResource {
    /**
     * Create a new note
     */
    @POST
    NoteDTO create(@NotNull @Valid CreateNoteDTO note);

    /**
     * Moves the expired scratch notes of all users to the trash and answers with their number.
     * Called regularly, e.g. by a scheduler; it needs no user.
     */
    @POST
    @Path("expiry")
    NoteExpiryDTO expireNotes();

    /**
     * List all notes for current user
     */
    @GET
    ListDTO<NoteDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    /**
     * Get specific note details
     */
    @GET
    @Path("{id}")
    NoteDTO read(@PathParam("id") UUID id);

    /**
     * Update a note
     */
    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") UUID id, @NotNull @Valid UpdateNoteDTO note);

    /**
     * Delete a note
     */
    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") UUID id);

    /**
     * Get notes for a specific entity
     */
    @GET
    @Path("/{businessModule}/{businessType}/{businessIdentifier}")
    ListDTO<NoteDTO> readNotesForEntity(@PathParam("businessModule") String businessModule,
            @PathParam("businessType") String businessType,
            @PathParam("businessIdentifier") String businessIdentifier,
            @BeanParam @Valid final ListRequestParamDTO listRequestParam);
}
