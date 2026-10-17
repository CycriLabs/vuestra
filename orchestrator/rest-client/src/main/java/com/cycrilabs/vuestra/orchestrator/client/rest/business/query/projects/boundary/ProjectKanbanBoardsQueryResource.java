package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectKanbanBoardsQueryResource {
    /**
     * Get all Kanban boards of a project
     *
     * @param projectSlug The project slug
     * @param requestParams Pagination parameters
     * @return List of boards
     */
    @GET
    ListDTO<KanbanBoardDTO> read(@PathParam("slug") final String projectSlug,
            @BeanParam @Valid final ListRequestParamDTO requestParams);

    /**
     * Get a Kanban board with its configuration
     *
     * @param projectSlug The project slug
     * @param boardId The board ID
     * @return The board
     */
    @GET
    @Path("{boardId}")
    KanbanBoardDTO read(@PathParam("slug") final String projectSlug,
            @PathParam("boardId") final UUID boardId);

    /**
     * Get the issues shown on a Kanban board, i.e. those matching the board's filter string,
     * grouped by swimlane and workflow state. A board whose stored board or swimlane filter is
     * invalid is rejected with HTTP 400.
     *
     * @param projectSlug The project slug
     * @param boardId The board ID
     * @return The issues of the board
     */
    @GET
    @Path("{boardId}/issues")
    KanbanBoardIssuesDTO readIssues(@PathParam("slug") final String projectSlug,
            @PathParam("boardId") final UUID boardId);
}
