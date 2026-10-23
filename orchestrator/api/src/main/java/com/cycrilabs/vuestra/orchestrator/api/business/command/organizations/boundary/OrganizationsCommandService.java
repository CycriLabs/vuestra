package com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateOrganizationDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands on the organizations of the current person. Organizations the person is not employed
 * by raise a {@link DataNotFoundException}, missing roles an
 * {@link com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException}
 * before any process is started.
 */
public interface OrganizationsCommandService {
    ProcessResponseDTO<OrganizationDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateOrganizationDTO> request);

    ProcessResponseDTO<OrganizationDTO> update(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateOrganizationDTO> request)
            throws DataNotFoundException;

    ProcessResponseDTO<OrganizationDTO> archive(@NotNull final UUID id)
            throws DataNotFoundException;

    ProcessResponseDTO<OrganizationDTO> restore(@NotNull final UUID id)
            throws DataNotFoundException;
}
