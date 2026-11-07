package com.cycrilabs.vuestra.orchestrator.core.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary.OrganizationTeamsQueryService;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.TeamsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationTeamsQueryServiceImpl implements OrganizationTeamsQueryService {
    private final TeamsService service;

    @Override
    public ListDTO<TeamDTO> read(final UUID organizationId) throws DataNotFoundException {
        return service.list(organizationId);
    }

    @Override
    public TeamDTO read(final UUID organizationId, final UUID teamId)
            throws DataNotFoundException {
        return service.read(organizationId, teamId);
    }
}
