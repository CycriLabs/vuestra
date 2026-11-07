package com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddTeamMembersDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.SaveTeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands on the teams of an organization; require the role admin or owner, with the same
 * errors as {@link OrganizationsCommandService}.
 */
public interface OrganizationTeamsCommandService {
    ProcessResponseDTO<TeamDTO> create(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<SaveTeamDTO> request)
            throws DataNotFoundException;

    ProcessResponseDTO<TeamDTO> update(@NotNull final UUID organizationId,
            @NotNull final UUID teamId,
            @NotNull @Valid final ProcessRequestDTO<SaveTeamDTO> request)
            throws DataNotFoundException;

    void delete(@NotNull final UUID organizationId, @NotNull final UUID teamId)
            throws DataNotFoundException;

    ProcessResponseDTO<TeamDTO> addMembers(@NotNull final UUID organizationId,
            @NotNull final UUID teamId,
            @NotNull @Valid final ProcessRequestDTO<AddTeamMembersDTO> request)
            throws DataNotFoundException;

    void removeMember(@NotNull final UUID organizationId, @NotNull final UUID teamId,
            @NotNull final UUID employmentId) throws DataNotFoundException;
}
