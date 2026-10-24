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
import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectSprintsCommandResource {
    /**
     * Create a planned sprint. Projects without Scrum enabled and an end date before the start
     * date are rejected with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param request The sprint to create
     * @return The created sprint
     */
    @POST
    ProcessResponseDTO<SprintDTO> create(@PathParam("slug") final String projectSlug,
            @NotNull @Valid final ProcessRequestDTO<CreateSprintDTO> request);

    /**
     * Update the name, goal and dates of a planned or active sprint; {@code null} keeps a field, a
     * blank goal removes it. Completed sprints and an end date before the start date are rejected
     * with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param sprintId The sprint ID
     * @param request The sprint changes
     * @return Update result
     */
    @POST
    @Path("{sprintId}")
    ProcessResponseDTO<Void> update(@PathParam("slug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId,
            @NotNull @Valid final ProcessRequestDTO<UpdateSprintDTO> request);

    /**
     * Delete a planned sprint and move its issues into the backlog. Active and completed sprints
     * are rejected with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param sprintId The sprint ID
     * @return Deletion result
     */
    @DELETE
    @Path("{sprintId}")
    ProcessResponseDTO<Void> delete(@PathParam("slug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId);

    /**
     * Start a planned sprint with the given dates. Sprints that are not planned, a second active
     * sprint and an end date before the start date are rejected with HTTP 400
     * {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param sprintId The sprint ID
     * @param request The dates and goal of the sprint
     * @return The started sprint
     */
    @POST
    @Path("{sprintId}/start")
    ProcessResponseDTO<SprintDTO> start(@PathParam("slug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId,
            @NotNull @Valid final ProcessRequestDTO<StartSprintDTO> request);

    /**
     * Complete the active sprint and move its unfinished issues into a planned sprint or the
     * backlog. Sprints that are not active and targets that are not other planned sprints of the
     * project are rejected with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param projectSlug The project slug
     * @param sprintId The sprint ID
     * @param request The target of the unfinished issues
     * @return The numbers and estimations of the done and moved issues
     */
    @POST
    @Path("{sprintId}/complete")
    ProcessResponseDTO<SprintCompletionDTO> complete(@PathParam("slug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId,
            @NotNull @Valid final ProcessRequestDTO<CompleteSprintDTO> request);
}
