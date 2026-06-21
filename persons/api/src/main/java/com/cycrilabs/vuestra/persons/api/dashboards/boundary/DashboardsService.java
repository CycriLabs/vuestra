package com.cycrilabs.vuestra.persons.api.dashboards.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface DashboardsService {
    DashboardDTO createDashboard(CreateDashboardDTO dashboard);

    ListDTO<DashboardDTO> readDashboards();

    DashboardDTO readDashboard(UUID id) throws DataNotFoundException;

    void deleteDashboard(UUID id) throws DataNotFoundException;

    WidgetDTO createWidget(UUID dashboardId, CreateWidgetDTO widget) throws DataNotFoundException;

    void updateWidgets(UUID dashboardId, List<UpdateWidgetDTO> widgets)
            throws DataNotFoundException;

    void updateWidget(UUID dashboardId, UUID widgetId, UpdateWidgetDTO widget)
            throws DataNotFoundException;

    void deleteWidget(UUID dashboardId, UUID widgetId) throws DataNotFoundException;
}

