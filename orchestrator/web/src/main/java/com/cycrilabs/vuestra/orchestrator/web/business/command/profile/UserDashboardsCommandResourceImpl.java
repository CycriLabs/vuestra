package com.cycrilabs.vuestra.orchestrator.web.business.command.profile;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.profile.boundary.UserDashboardsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.profile.boundary.UserDashboardsCommandResource;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;

@RequiredArgsConstructor
@RequestScoped
public class UserDashboardsCommandResourceImpl implements UserDashboardsCommandResource {
    private final UserDashboardsCommandService service;

    @Override
    public ProcessResponseDTO<DashboardDTO> createDashboard(
            final ProcessRequestDTO<CreateDashboardDTO> payload) {
        return UserDashboardErrors.answer(() -> service.createDashboard(payload));
    }

    @Override
    public ProcessResponseDTO<String> deleteDashboard(final UUID id) {
        return service.deleteDashboard(id);
    }

    @Override
    public ProcessResponseDTO<WidgetDTO> createWidget(final UUID dashboardId,
            final ProcessRequestDTO<CreateWidgetDTO> payload) {
        return UserDashboardErrors.answer(() -> service.createWidget(dashboardId, payload));
    }

    @Override
    public ProcessResponseDTO<String> updateWidgets(final UUID dashboardId,
            final ProcessRequestDTO<List<UpdateWidgetDTO>> payload) {
        return UserDashboardErrors.answer(() -> service.updateWidgets(dashboardId, payload));
    }

    @Override
    public ProcessResponseDTO<String> updateWidget(final UUID dashboardId, final UUID widgetId,
            final ProcessRequestDTO<UpdateWidgetDTO> payload) {
        return UserDashboardErrors.answer(
                () -> service.updateWidget(dashboardId, widgetId, payload));
    }

    @Override
    public ProcessResponseDTO<String> deleteWidget(final UUID dashboardId, final UUID widgetId) {
        return service.deleteWidget(dashboardId, widgetId);
    }
}
