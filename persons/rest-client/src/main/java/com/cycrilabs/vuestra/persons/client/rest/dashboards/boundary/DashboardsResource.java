package com.cycrilabs.vuestra.persons.client.rest.dashboards.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DashboardsResource {
    @POST
    DashboardDTO createDashboard(@NotNull @Valid final CreateDashboardDTO dashboard);

    @GET
    ListDTO<DashboardDTO> readDashboards();

    @GET
    @Path("{id}")
    DashboardDTO readDashboard(@PathParam("id") @NotNull final UUID id);

    @DELETE
    @Path("{id}")
    void deleteDashboard(@PathParam("id") @NotNull final UUID id);

    @POST
    @Path("{dashboardId}/widgets")
    WidgetDTO createWidget(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @NotNull @Valid final CreateWidgetDTO widget);

    @PUT
    @Path("{dashboardId}/widgets")
    Response updateWidgets(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @NotNull final List<@Valid UpdateWidgetDTO> widgets);

    @PATCH
    @Path("{dashboardId}/widgets/{widgetId}")
    Response updateWidget(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @PathParam("widgetId") @NotNull final UUID widgetId,
            @NotNull @Valid final UpdateWidgetDTO widget);

    @DELETE
    @Path("{dashboardId}/widgets/{widgetId}")
    Response deleteWidget(
            @PathParam("dashboardId") @NotNull final UUID dashboardId,
            @PathParam("widgetId") @NotNull final UUID widgetId);
}

