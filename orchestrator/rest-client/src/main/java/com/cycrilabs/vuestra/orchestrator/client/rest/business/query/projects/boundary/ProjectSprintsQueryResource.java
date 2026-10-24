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

import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.client.rest.sprints.entity.SprintsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectSprintsQueryResource {
    /**
     * Get the sprints of a project, ordered by start date (sprints without one last) and
     * creation.
     *
     * @param projectSlug The project slug
     * @param requestParams Pagination parameters and the {@code state} filter
     * @return List of sprints
     */
    @GET
    ListDTO<SprintDTO> read(@PathParam("slug") final String projectSlug,
            @BeanParam @Valid final SprintsRequestParamDTO requestParams);

    /**
     * Get a sprint
     *
     * @param projectSlug The project slug
     * @param sprintId The sprint ID
     * @return The sprint
     */
    @GET
    @Path("{sprintId}")
    SprintDTO read(@PathParam("slug") final String projectSlug,
            @PathParam("sprintId") final UUID sprintId);
}
