package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary.OrganizationTeamsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.AddTeamMembersProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.CreateTeamProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.DeleteTeamProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.OrganizationProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.RemoveTeamMemberProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.UpdateTeamProcess;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddTeamMembersDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.SaveTeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks membership and the role admin or owner before starting a process, see
 * {@link OrganizationsCommandServiceImpl}.
 */
@RequiredArgsConstructor
@RequestScoped
public class OrganizationTeamsCommandServiceImpl implements OrganizationTeamsCommandService {
    private final ProcessStarter processStarter;
    private final OrganizationsService organizationsService;

    @Override
    public ProcessResponseDTO<TeamDTO> create(final UUID organizationId,
            final ProcessRequestDTO<SaveTeamDTO> request) throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(CreateTeamProcess.class, request,
                Map.of(OrganizationProcessConstants.ORGANIZATION_ID, organizationId));
    }

    @Override
    public ProcessResponseDTO<TeamDTO> update(final UUID organizationId, final UUID teamId,
            final ProcessRequestDTO<SaveTeamDTO> request) throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(UpdateTeamProcess.class, request,
                variables(organizationId, teamId));
    }

    @Override
    public void delete(final UUID organizationId, final UUID teamId)
            throws DataNotFoundException {
        requireAdmin(organizationId);
        processStarter.startProcess(DeleteTeamProcess.class, variables(organizationId, teamId));
    }

    @Override
    public ProcessResponseDTO<TeamDTO> addMembers(final UUID organizationId, final UUID teamId,
            final ProcessRequestDTO<AddTeamMembersDTO> request) throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(AddTeamMembersProcess.class, request,
                variables(organizationId, teamId));
    }

    @Override
    public void removeMember(final UUID organizationId, final UUID teamId,
            final UUID employmentId) throws DataNotFoundException {
        requireAdmin(organizationId);
        processStarter.startProcess(RemoveTeamMemberProcess.class, Map.of(
                OrganizationProcessConstants.ORGANIZATION_ID, organizationId,
                ProcessConstants.ENTITY_ID, teamId,
                OrganizationProcessConstants.EMPLOYMENT_ID, employmentId));
    }

    private void requireAdmin(final UUID organizationId) throws DataNotFoundException {
        OrganizationsCommandServiceImpl.requireRole(organizationsService, organizationId,
                OrganizationsCommandServiceImpl.ADMIN_ROLES);
    }

    private static Map<String, Object> variables(final UUID organizationId, final UUID teamId) {
        return Map.of(OrganizationProcessConstants.ORGANIZATION_ID, organizationId,
                ProcessConstants.ENTITY_ID, teamId);
    }
}
