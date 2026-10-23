package com.cycrilabs.vuestra.orchestrator.core.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary.OrganizationsQueryService;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationsQueryServiceImpl implements OrganizationsQueryService {
    private final OrganizationsService service;

    @Override
    public ListDTO<OrganizationDTO> read(final PersonStatus status) {
        return service.readMine(status);
    }

    @Override
    public OrganizationDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }
}
