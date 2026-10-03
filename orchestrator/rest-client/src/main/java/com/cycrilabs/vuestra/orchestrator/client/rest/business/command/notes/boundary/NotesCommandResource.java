package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notes.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotesCommandResource {
    /**
     * Create a new note, optionally attached to a business entity.
     */
    @POST
    ProcessResponseDTO<NoteDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateNoteDTO> request);

    /**
     * Update a note.
     */
    @PATCH
    @Path("{id}")
    ProcessResponseDTO<NoteDTO> update(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateNoteDTO> request);

    /**
     * Delete a note.
     */
    @DELETE
    @Path("{id}")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id);
}
