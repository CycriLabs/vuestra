package com.cycrilabs.vuestra.orchestrator.core.business.command.profile;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.profile.boundary.UserDashboardsCommandService;
import com.cycrilabs.vuestra.persons.api.dashboards.boundary.DashboardsService;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class UserDashboardsCommandServiceImpl implements UserDashboardsCommandService {
    // TODO: convert to BPM processes when needed
    private final ProcessStarter processStarter;
    private final AuthenticatedUser authenticatedUser;
    private final DashboardsService dashboardsService;

    @Override
    public ProcessResponseDTO<DashboardDTO> createDashboard(
            final ProcessRequestDTO<CreateDashboardDTO> payload) {
        payload.getData().setCreator(authenticatedUser.getCreator());
        final DashboardDTO result = dashboardsService.createDashboard(payload.getData());
        return new ProcessResponseDTO<>();
    }

    @Override
    public ProcessResponseDTO<String> deleteDashboard(final UUID id) {
        try {
            dashboardsService.deleteDashboard(id);
            return new ProcessResponseDTO<>();
        } catch (final DataNotFoundException e) {
            // TODO
            return null;
        }
    }

    @Override
    public ProcessResponseDTO<WidgetDTO> createWidget(final UUID dashboardId,
            final ProcessRequestDTO<CreateWidgetDTO> payload) {
        try {
            final WidgetDTO widget = dashboardsService.createWidget(dashboardId, payload.getData());
            return new ProcessResponseDTO<>();
        } catch (final DataNotFoundException e) {
            // TODO
            return null;
        }
    }

    @Override
    public ProcessResponseDTO<String> updateWidgets(final UUID dashboardId,
            final ProcessRequestDTO<List<UpdateWidgetDTO>> payload) {
        try {
            dashboardsService.updateWidgets(dashboardId, payload.getData());
            return new ProcessResponseDTO<>();
        } catch (final DataNotFoundException e) {
            // TODO
            return null;
        }
    }

    @Override
    public ProcessResponseDTO<String> updateWidget(final UUID dashboardId, final UUID widgetId,
            final ProcessRequestDTO<UpdateWidgetDTO> payload) {
        try {
            dashboardsService.updateWidget(dashboardId, widgetId, payload.getData());
            return new ProcessResponseDTO<>();
        } catch (final DataNotFoundException e) {
            // TODO
            return null;
        }
    }

    @Override
    public ProcessResponseDTO<String> deleteWidget(final UUID dashboardId, final UUID widgetId) {
        try {
            dashboardsService.deleteWidget(dashboardId, widgetId);
            return new ProcessResponseDTO<>();
        } catch (final DataNotFoundException e) {
            // TODO
            return null;
        }
    }
}
