package com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddEmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands on the employees of an organization; require the role admin or owner, with the same
 * errors as {@link OrganizationsCommandService}. Granting or revoking the role owner by others
 * than owners raises an
 * {@link com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException}
 * too.
 */
public interface OrganizationEmployeesCommandService {
    ProcessResponseDTO<EmployeeDTO> add(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<AddEmployeeDTO> request)
            throws DataNotFoundException;

    ProcessResponseDTO<EmployeeDTO> update(@NotNull final UUID organizationId,
            @NotNull final UUID employmentId,
            @NotNull @Valid final ProcessRequestDTO<UpdateEmploymentDTO> request)
            throws DataNotFoundException;

    void remove(@NotNull final UUID organizationId, @NotNull final UUID employmentId)
            throws DataNotFoundException;
}
