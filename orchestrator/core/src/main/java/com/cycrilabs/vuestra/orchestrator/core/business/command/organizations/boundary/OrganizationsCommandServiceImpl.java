package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.boundary;

import java.text.MessageFormat;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary.OrganizationsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.ArchiveOrganizationProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.CreateOrganizationProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.RestoreOrganizationProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.UpdateOrganizationProcess;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateOrganizationDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks membership and role before starting a process, because a process reports every error
 * as validation error; the services check them again within the process.
 */
@RequiredArgsConstructor
@RequestScoped
public class OrganizationsCommandServiceImpl implements OrganizationsCommandService {
    public static final Set<OrganizationRole> ADMIN_ROLES =
            EnumSet.of(OrganizationRole.OWNER, OrganizationRole.ADMIN);
    public static final Set<OrganizationRole> OWNER_ROLES = EnumSet.of(OrganizationRole.OWNER);

    private final ProcessStarter processStarter;
    private final OrganizationsService organizationsService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public ProcessResponseDTO<OrganizationDTO> create(
            final ProcessRequestDTO<CreateOrganizationDTO> request) {
        if (authenticatedUser.getPersonId() == null) {
            throw new OrganizationAccessDeniedException("No person is connected to the login.");
        }
        return processStarter.startProcess(CreateOrganizationProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<OrganizationDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateOrganizationDTO> request) throws DataNotFoundException {
        requireRole(organizationsService, id, ADMIN_ROLES);
        return processStarter.startProcess(UpdateOrganizationProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<OrganizationDTO> archive(final UUID id)
            throws DataNotFoundException {
        requireRole(organizationsService, id, OWNER_ROLES);
        return processStarter.startProcess(ArchiveOrganizationProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<OrganizationDTO> restore(final UUID id)
            throws DataNotFoundException {
        requireRole(organizationsService, id, OWNER_ROLES);
        return processStarter.startProcess(RestoreOrganizationProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    /**
     * Require one of the roles within the organization of the current person.
     *
     * @throws DataNotFoundException
     *         if the person is not a member of the organization
     * @throws OrganizationAccessDeniedException
     *         if the person has none of the roles
     */
    public static OrganizationDTO requireRole(final OrganizationsService organizationsService,
            final UUID id, final Set<OrganizationRole> roles) throws DataNotFoundException {
        final OrganizationDTO organization = organizationsService.read(id);
        if (!roles.contains(organization.getMyRole())) {
            throw new OrganizationAccessDeniedException(MessageFormat.format(
                    "The role {0} within organization \"{1}\" does not allow this; required is "
                            + "one of {2}.", organization.getMyRole(), id, roles));
        }
        return organization;
    }
}
