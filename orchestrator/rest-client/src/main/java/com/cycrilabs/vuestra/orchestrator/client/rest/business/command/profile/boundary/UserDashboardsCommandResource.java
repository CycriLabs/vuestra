package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.profile.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface UserDashboardsCommandResource {
    @POST
    ProcessResponseDTO<DashboardDTO> createDashboard(
            @NotNull @Valid final ProcessRequestDTO<CreateDashboardDTO> payload);

    @DELETE
    @Path("{id}")
    ProcessResponseDTO<String> deleteDashboard(@PathParam("id") @NotNull final UUID id);

    @POST
    @Path("{dashboardId}/widgets")
    ProcessResponseDTO<WidgetDTO> createWidget(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @NotNull @Valid final ProcessRequestDTO<CreateWidgetDTO> payload);

    @PUT
    @Path("{dashboardId}/widgets")
    ProcessResponseDTO<String> updateWidgets(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @NotNull @Valid final ProcessRequestDTO<List<UpdateWidgetDTO>> payload);

    @PATCH
    @Path("{dashboardId}/widgets/{widgetId}")
    ProcessResponseDTO<String> updateWidget(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @PathParam("widgetId") @NotNull final UUID widgetId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWidgetDTO> payload);

    @DELETE
    @Path("{dashboardId}/widgets/{widgetId}")
    ProcessResponseDTO<String> deleteWidget(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @PathParam("widgetId") @NotNull final UUID widgetId);
}
