package com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface UserDashboardsQueryService {
    ListDTO<DashboardDTO> readDashboards();

    DashboardDTO readDashboard(@NotNull final UUID id) throws DataNotFoundException;
}
