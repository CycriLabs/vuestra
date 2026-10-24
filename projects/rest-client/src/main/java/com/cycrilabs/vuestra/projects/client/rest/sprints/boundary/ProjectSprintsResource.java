package com.cycrilabs.vuestra.projects.client.rest.sprints.boundary;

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

import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;
import com.cycrilabs.vuestra.projects.client.rest.sprints.entity.SprintsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * REST resource for the sprints of a project.
 * <p>
 * Sprints are time-boxed iterations of Scrum-enabled projects. They are planned, then started
 * (active) and finally completed; a project has at most one active sprint.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ProjectSprintsResource {
    /**
     * Create a planned sprint. Projects without Scrum enabled and an end date before the start
     * date are rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param payload the sprint to create
     * @return the created sprint
     */
    @POST
    SprintDTO create(@PathParam("projectSlug") final String projectSlug,
            @NotNull @Valid final CreateSprintDTO payload);

    /**
     * Retrieve the sprints of the project, by default ordered by start date (sprints without one
     * last) and creation.
     *
     * @param projectSlug the project slug
     * @param requestParams pagination, sorting and the {@code state} filter
     * @return list of sprints
     */
    @GET
    ListDTO<SprintDTO> read(@PathParam("projectSlug") final String projectSlug,
            @BeanParam @Valid final SprintsRequestParamDTO requestParams);

    /**
     * Retrieve a sprint.
     *
     * @param projectSlug the project slug
     * @param sprintId the sprint ID
     * @return the sprint
     */
    @GET
    @Path("{sprintId}")
    SprintDTO read(@PathParam("projectSlug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId);

    /**
     * Update the name, goal and dates of a planned or active sprint. Fields that are {@code null}
     * are kept, a blank goal removes the goal. Completed sprints and an end date before the start
     * date are rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param sprintId the sprint ID
     * @param payload the changes
     * @return HTTP 204
     */
    @PUT
    @Path("{sprintId}")
    Response update(@PathParam("projectSlug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId,
            @NotNull @Valid final UpdateSprintDTO payload);

    /**
     * Delete a planned sprint. Active and completed sprints are rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param sprintId the sprint ID
     * @return HTTP 204
     */
    @DELETE
    @Path("{sprintId}")
    Response delete(@PathParam("projectSlug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId);

    /**
     * Start a planned sprint with the given dates; a goal that is {@code null} is kept. Sprints
     * that are not planned, a second active sprint, projects without Scrum enabled and an end date
     * before the start date are rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param sprintId the sprint ID
     * @param payload the dates and goal of the sprint
     * @return the started sprint
     */
    @POST
    @Path("{sprintId}/start")
    SprintDTO start(@PathParam("projectSlug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId,
            @NotNull @Valid final StartSprintDTO payload);

    /**
     * Complete the active sprint. Its unfinished issues, i.e. those not in a workflow state of the
     * {@code DONE} category, are moved into the given planned sprint, or into the backlog if no
     * target is given; done issues stay in the sprint. Sprints that are not active and targets
     * that are not planned sprints of the project are rejected with HTTP 400.
     *
     * @param projectSlug the project slug
     * @param sprintId the sprint ID
     * @param payload the target of the unfinished issues
     * @return the numbers and estimations of the done and moved issues
     */
    @POST
    @Path("{sprintId}/complete")
    SprintCompletionDTO complete(@PathParam("projectSlug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId,
            @NotNull @Valid final CompleteSprintDTO payload);
}
