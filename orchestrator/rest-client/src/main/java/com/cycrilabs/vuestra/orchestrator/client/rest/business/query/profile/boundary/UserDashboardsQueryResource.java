package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.profile.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface UserDashboardsQueryResource {
    @GET
    ListDTO<DashboardDTO> readDashboards();

    @GET
    @Path("{id}")
    DashboardDTO readDashboard(@PathParam("id") @NotNull final UUID id);
}
