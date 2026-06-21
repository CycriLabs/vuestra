package com.cycrilabs.vuestra.projects.client.rest.projects.boundary;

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
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectsResource {
    @POST
    ProjectDTO create(@NotNull @Valid final CreateProjectDTO project,
            @BeanParam final ExecutionParamDTO executionParams);

    @GET
    ListDTO<ProjectDTO> read(@BeanParam @Valid final ProjectsRequestDTO requestParams);

    @GET
    @Path("{slug}")
    ProjectDTO read(@PathParam("slug") final String slug);

    @PUT
    @Path("{slug}")
    Response update(@PathParam("slug") final String slug,
            @NotNull @Valid final UpdateProjectDTO project);

    @DELETE
    @Path("{slug}")
    Response delete(@PathParam("slug") final String slug);

    @GET
    @Path("{slug}/assignees")
    ListDTO<String> getProjectAssignees(@PathParam("slug") final String slug,
            @BeanParam @Valid final ListRequestParamDTO requestParams);
}
