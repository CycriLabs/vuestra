package com.cycrilabs.vuestra.orchestrator.web.business.query.profile.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary.UserDashboardsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.profile.boundary.UserDashboardsQueryResource;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class UserDashboardsQueryResourceImpl implements UserDashboardsQueryResource {
    private final UserDashboardsQueryService service;

    @Override
    public ListDTO<DashboardDTO> readDashboards() {
        return service.readDashboards();
    }

    @Override
    public DashboardDTO readDashboard(final UUID id) {
        try {
            return service.readDashboard(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
