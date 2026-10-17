package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectKanbanBoardsCommandResource {
    /**
     * Create a new Kanban board for the project. A board that violates a rule, e.g. a workflow
     * other than the one of the project or an invalid board or swimlane filter string, is
     * rejected with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param request The board to create
     * @return The created board
     */
    @POST
    ProcessResponseDTO<KanbanBoardDTO> create(@PathParam("slug") final String projectSlug,
            @NotNull @Valid final ProcessRequestDTO<CreateKanbanBoardDTO> request);

    /**
     * Update the configuration of a Kanban board: name, description, filter string, visible
     * states, column settings such as WIP limits, and swimlanes. A board that violates a rule is
     * rejected with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param boardId The board ID
     * @param request The board changes
     * @return Update result
     */
    @POST
    @Path("{boardId}")
    ProcessResponseDTO<Void> update(@PathParam("slug") final String projectSlug,
            @PathParam("boardId") final UUID boardId,
            @NotNull @Valid final ProcessRequestDTO<UpdateKanbanBoardDTO> request);

    /**
     * Delete a Kanban board.
     *
     * @param projectSlug The project slug
     * @param boardId The board ID
     * @return Deletion result
     */
    @DELETE
    @Path("{boardId}")
    ProcessResponseDTO<Void> delete(@PathParam("slug") final String projectSlug,
            @PathParam("boardId") final UUID boardId);
}
