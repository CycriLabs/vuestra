package com.cycrilabs.vuestra.projects.client.rest.kanban.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * REST resource for managing Kanban boards within a project.
 * <p>
 * Kanban boards provide a visual way to manage workflow states and track issues.
 * Each board is linked to a workflow, and its columns represent workflow states.
 * Boards can define a filter limiting the issues shown on the board and swimlanes to group these
 * issues based on filter criteria.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ProjectKanbanBoardsResource {
    /**
     * Create a new Kanban board for the project. Invalid board or swimlane filter strings are
     * rejected with HTTP 400, see {@link #update} for their syntax.
     *
     * @param projectSlug the project slug
     * @param payload the board creation data including workflow reference and optional swimlanes
     * @param executionParams execution context parameters
     * @return the created Kanban board
     */
    @POST
    KanbanBoardDTO create(@PathParam("projectSlug") final String projectSlug,
            @NotNull @Valid final CreateKanbanBoardDTO payload,
            @Valid @BeanParam final ExecutionParamDTO executionParams);

    /**
     * Retrieve all Kanban boards for the project.
     *
     * @param projectSlug the project slug
     * @param requestParams pagination and filtering parameters
     * @return list of Kanban boards
     */
    @GET
    ListDTO<KanbanBoardDTO> read(@PathParam("projectSlug") final String projectSlug,
            @BeanParam @Valid final ListRequestParamDTO requestParams);

    /**
     * Retrieve a specific Kanban board by its ID.
     * <p>
     * The returned board includes:
     * - Board configuration (name, description, filter string, workflow reference)
     * - List of visible state IDs (columns)
     * - List of swimlane configurations with filter strings
     *
     * @param projectSlug the project slug
     * @param boardId the unique identifier of the board
     * @return the Kanban board with full configuration
     */
    @GET
    @Path("{boardId}")
    KanbanBoardDTO read(@PathParam("projectSlug") final String projectSlug,
            @PathParam("boardId") final UUID boardId);

    /**
     * Retrieve the issues shown on a Kanban board.
     * <p>
     * The result contains the project's issues in the visible states of the board that match the
     * board's filter string (all of them if the board has none), grouped by swimlane and state:
     * - Swimlanes in position order, followed by a default swimlane (without ID and name) holding
     *   the issues that match no swimlane filter
     * - An issue appears in the first swimlane whose filter it matches only
     * - Each swimlane lists every visible state in workflow order with its issues
     * <p>
     * A board whose stored board or swimlane filter is invalid is rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param boardId the unique identifier of the board
     * @return the issues of the board grouped by swimlane and state
     */
    @GET
    @Path("{boardId}/issues")
    KanbanBoardIssuesDTO readIssues(@PathParam("projectSlug") final String projectSlug,
            @PathParam("boardId") final UUID boardId);

    /**
     * Update a Kanban board's configuration.
     * <p>
     * This endpoint allows updating:
     * - Board name, description and filter string, a blank filter string removes the filter
     * - Which workflow states are visible as columns
     * - Swimlane configurations and filter strings
     * <p>
     * Board and swimlane filter strings consist of whitespace separated
     * {@code key:value[,value...]} terms with the keys {@code assignee}, {@code type} and
     * {@code priority}, e.g. {@code assignee:jdoe priority:HIGH,URGENT type:BUG}. The board filter
     * string limits the issues shown on the board, the swimlane filter strings group these
     * issues. Invalid filter strings are rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param boardId the unique identifier of the board
     * @param payload the updated board configuration
     * @param executionParams execution context parameters
     * @return HTTP response indicating success or failure
     */
    @PUT
    @Path("{boardId}")
    Response update(@PathParam("projectSlug") final String projectSlug,
            @PathParam("boardId") final UUID boardId,
            @NotNull @Valid final UpdateKanbanBoardDTO payload,
            @Valid @BeanParam final ExecutionParamDTO executionParams);

    /**
     * Delete a Kanban board.
     *
     * @param projectSlug the project slug
     * @param boardId the unique identifier of the board
     * @return HTTP response indicating success or failure
     */
    @DELETE
    @Path("{boardId}")
    Response delete(@PathParam("projectSlug") final String projectSlug,
            @PathParam("boardId") final UUID boardId);
}
