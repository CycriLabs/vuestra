package com.cycrilabs.vuestra.orchestrator.core.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary.OrganizationEmployeesQueryService;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.EmployeesService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationEmployeesQueryServiceImpl implements OrganizationEmployeesQueryService {
    private final EmployeesService service;

    @Override
    public ListDTO<EmployeeDTO> read(final UUID organizationId,
            final EmployeesRequestDTO request) throws DataNotFoundException {
        return service.list(organizationId, request);
    }
}
