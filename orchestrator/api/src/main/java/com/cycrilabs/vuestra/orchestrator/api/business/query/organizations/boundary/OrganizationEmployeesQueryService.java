package com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface OrganizationEmployeesQueryService {
    ListDTO<EmployeeDTO> read(@NotNull final UUID organizationId,
            @NotNull final EmployeesRequestDTO request) throws DataNotFoundException;
}
