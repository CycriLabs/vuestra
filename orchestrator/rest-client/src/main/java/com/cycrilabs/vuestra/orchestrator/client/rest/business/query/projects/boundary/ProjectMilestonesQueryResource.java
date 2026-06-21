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

import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.client.rest.milestones.entity.MilestonesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ProjectMilestonesQueryResource {
    @GET
    ListDTO<MilestoneDTO> read(@PathParam("slug") String projectSlug,
            @BeanParam @Valid final MilestonesRequestParamDTO requestParams);

    @GET
    @Path("{milestoneId}")
    MilestoneDTO read(@PathParam("milestoneId") final UUID milestoneId);
}

