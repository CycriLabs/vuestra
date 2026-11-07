package com.cycrilabs.vuestra.orchestrator.web.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary.OrganizationTeamsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary.OrganizationTeamsQueryResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationTeamsQueryResourceImpl implements OrganizationTeamsQueryResource {
    private final OrganizationTeamsQueryService service;

    @Override
    public ListDTO<TeamDTO> read(final UUID organizationId) {
        try {
            return service.read(organizationId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public TeamDTO read(final UUID organizationId, final UUID teamId) {
        try {
            return service.read(organizationId, teamId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
