package com.cycrilabs.vuestra.orchestrator.core.business.query.profile.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary.UserDashboardsQueryService;
import com.cycrilabs.vuestra.persons.api.dashboards.boundary.DashboardsService;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class UserDashboardsQueryServiceImpl implements UserDashboardsQueryService {
    private final DashboardsService service;

    @Override
    public ListDTO<DashboardDTO> readDashboards() {
        return service.readDashboards();
    }

    @Override
    public DashboardDTO readDashboard(final UUID id) throws DataNotFoundException {
        return service.readDashboard(id);
    }
}
