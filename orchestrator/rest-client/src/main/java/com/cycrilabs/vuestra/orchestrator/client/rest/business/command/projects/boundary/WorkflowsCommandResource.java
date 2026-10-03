package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateWorkflowPayloadDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WorkflowsCommandResource {
    @POST
    ProcessResponseDTO<WorkflowDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateWorkflowPayloadDTO> payload,
            @BeanParam final ExecutionParamDTO executionParams
    );

    @PUT
    @Path("{id}")
    ProcessResponseDTO<String> update(
            @PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateWorkflowDTO> payload
    );

    @POST
    @Path("{id}")
    ProcessResponseDTO<String> delete(@PathParam("id") final UUID id);
}
