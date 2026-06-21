package com.cycrilabs.vuestra.projects.client.rest.milestones.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.projects.client.rest.milestones.entity.MilestonesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ProjectMilestonesResource {
    @POST
    MilestoneDTO create(@PathParam("projectSlug") final String projectSlug,
            @NotNull @Valid final CreateMilestoneDTO payload,
            @Valid @BeanParam final ExecutionParamDTO executionParams);

    @GET
    ListDTO<MilestoneDTO> read(@PathParam("projectSlug") String projectSlug,
            @BeanParam @Valid final MilestonesRequestParamDTO requestParams);

    @GET
    @Path("{milestoneId}")
    MilestoneDTO read(@PathParam("milestoneId") final UUID milestoneId);

    @PATCH
    @Path("{milestoneId}")
    Response update(@PathParam("milestoneId") final UUID milestoneId,
            @NotNull @Valid final UpdateMilestoneDTO payload,
            @BeanParam final ExecutionParamDTO executionParams
    );

    @DELETE
    @Path("{milestoneId}")
    Response delete(@PathParam("milestoneId") final UUID milestoneId);
}

