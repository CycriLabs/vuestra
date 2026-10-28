package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ProjectMilestonesCommandResource {
    @POST
    ProcessResponseDTO<MilestoneDTO> create(@PathParam("slug") final String projectSlug,
            @NotNull @Valid final ProcessRequestDTO<CreateMilestoneDTO> payload,
            @Valid @BeanParam final ExecutionParamDTO executionParams);

    @POST
    @Path("{milestoneId}")
    ProcessResponseDTO<String> update(@PathParam("milestoneId") final UUID milestoneId,
            @NotNull @Valid final ProcessRequestDTO<UpdateMilestoneDTO> payload,
            @BeanParam final ExecutionParamDTO executionParams
    );

    @DELETE
    @Path("{milestoneId}")
    ProcessResponseDTO<String> delete(@PathParam("milestoneId") final UUID milestoneId);
}

