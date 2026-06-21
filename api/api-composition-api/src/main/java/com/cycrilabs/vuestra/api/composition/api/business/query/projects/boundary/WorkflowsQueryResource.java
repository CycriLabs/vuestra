package com.cycrilabs.vuestra.api.composition.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WorkflowsQueryResource {
    @GET
    ListDTO<WorkflowDTO> read(@BeanParam @Valid final ListRequestParamDTO requestParams);

    @GET
    @Path("{id}")
    WorkflowDTO read(@PathParam("id") final UUID id);

    @GET
    @Path("{id}/states/{stateId}/transitions")
    ListDTO<WorkflowTransitionDTO> getValidTransitions(@PathParam("id") final UUID id,
            @PathParam("stateId") final UUID stateId);
}
