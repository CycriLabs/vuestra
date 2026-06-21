package com.cycrilabs.vuestra.orchestrator.api.business.command.profile.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;

public interface UserDashboardsCommandService {
    ProcessResponseDTO<DashboardDTO> createDashboard(
            @NotNull @Valid final ProcessRequestDTO<CreateDashboardDTO> payload);

    ProcessResponseDTO<String> deleteDashboard(@NotNull final UUID id);

    ProcessResponseDTO<WidgetDTO> createWidget(
            @NotNull final UUID dashboardId,
            @NotNull @Valid final ProcessRequestDTO<CreateWidgetDTO> payload);

    ProcessResponseDTO<String> updateWidgets(
            @NotNull final UUID dashboardId,
            @NotNull @Valid final ProcessRequestDTO<List<UpdateWidgetDTO>> payload);

    ProcessResponseDTO<String> updateWidget(
            @NotNull final UUID dashboardId,
            @NotNull final UUID widgetId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWidgetDTO> payload);

    ProcessResponseDTO<String> deleteWidget(
            @NotNull final UUID dashboardId,
            @NotNull final UUID widgetId);
}
