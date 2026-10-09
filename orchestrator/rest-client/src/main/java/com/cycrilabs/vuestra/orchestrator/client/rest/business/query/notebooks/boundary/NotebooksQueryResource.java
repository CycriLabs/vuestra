package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notebooks.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotebooksQueryResource {
    /**
     * List the notebooks of the current user.
     */
    @GET
    ListDTO<NotebookDTO> readAll();
}
