package com.cycrilabs.vuestra.projects.client.rest.workflows.boundary;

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
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WorkflowsResource {
    @POST
    WorkflowDTO create(@NotNull @Valid final CreateWorkflowDTO workflow,
            @BeanParam final ExecutionParamDTO executionParams);

    @GET
    ListDTO<WorkflowDTO> read(@BeanParam @Valid final ListRequestParamDTO requestParams);

    @GET
    @Path("{id}")
    WorkflowDTO read(@PathParam("id") final UUID id);

    @PUT
    @Path("{id}")
    Response update(@PathParam("id") final UUID id,
            @NotNull @Valid final UpdateWorkflowDTO workflow);

    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);

    @GET
    @Path("{id}/states/{stateId}/transitions")
    ListDTO<WorkflowTransitionDTO> getValidTransitions(@PathParam("id") final UUID id,
            @PathParam("stateId") final UUID stateId);
}
