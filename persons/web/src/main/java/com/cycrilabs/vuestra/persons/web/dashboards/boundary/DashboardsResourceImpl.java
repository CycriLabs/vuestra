package com.cycrilabs.vuestra.persons.web.dashboards.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.dashboards.boundary.DashboardsService;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.InvalidWidgetException;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;
import com.cycrilabs.vuestra.persons.client.rest.dashboards.boundary.DashboardsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DashboardsResourceImpl implements DashboardsResource {
    private final DashboardsService dashboardsController;

    @Override
    public DashboardDTO createDashboard(final CreateDashboardDTO dashboard) {
        try {
            return dashboardsController.createDashboard(dashboard);
        } catch (final InvalidWidgetException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public ListDTO<DashboardDTO> readDashboards() {
        return dashboardsController.readDashboards();
    }

    @Override
    public DashboardDTO readDashboard(final UUID id) {
        try {
            return dashboardsController.readDashboard(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public void deleteDashboard(final UUID id) {
        try {
            dashboardsController.deleteDashboard(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public WidgetDTO createWidget(final UUID dashboardId, final CreateWidgetDTO widget) {
        try {
            return dashboardsController.createWidget(dashboardId, widget);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidWidgetException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public Response updateWidgets(final UUID dashboardId, final List<UpdateWidgetDTO> widgets) {
        try {
            dashboardsController.updateWidgets(dashboardId, widgets);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidWidgetException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public Response updateWidget(final UUID dashboardId, final UUID widgetId,
            final UpdateWidgetDTO widget) {
        try {
            dashboardsController.updateWidget(dashboardId, widgetId, widget);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidWidgetException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public Response deleteWidget(final UUID dashboardId, final UUID widgetId) {
        try {
            dashboardsController.deleteWidget(dashboardId, widgetId);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}

