package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotesQueryResource {
    /**
     * Get a specific note.
     */
    @GET
    @Path("{id}")
    NoteDTO read(@PathParam("id") final @NotNull UUID id);

    /**
     * List all notes.
     */
    @GET
    ListDTO<NoteDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    /**
     * List all notes attached to a specific business entity.
     */
    @GET
    @Path("{businessModule}/{businessType}/{businessIdentifier}")
    ListDTO<NoteDTO> readForBusinessEntity(
            @PathParam("businessModule") final String businessModule,
            @PathParam("businessType") final String businessType,
            @PathParam("businessIdentifier") final String businessIdentifier,
            @BeanParam @Valid final ListRequestParamDTO listRequestParam);
}
