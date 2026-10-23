package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary.OrganizationEmployeesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.AddEmployeeProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.OrganizationProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.RemoveEmployeeProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.UpdateEmployeeProcess;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddEmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks membership and the role admin or owner before starting a process, see
 * {@link OrganizationsCommandServiceImpl}.
 */
@RequiredArgsConstructor
@RequestScoped
public class OrganizationEmployeesCommandServiceImpl
        implements OrganizationEmployeesCommandService {
    private final ProcessStarter processStarter;
    private final OrganizationsService organizationsService;

    @Override
    public ProcessResponseDTO<EmployeeDTO> add(final UUID organizationId,
            final ProcessRequestDTO<AddEmployeeDTO> request) throws DataNotFoundException {
        OrganizationsCommandServiceImpl.requireRole(organizationsService, organizationId,
                OrganizationsCommandServiceImpl.ADMIN_ROLES);
        return processStarter.startProcess(AddEmployeeProcess.class, request,
                Map.of(OrganizationProcessConstants.ORGANIZATION_ID, organizationId));
    }

    @Override
    public ProcessResponseDTO<EmployeeDTO> update(final UUID organizationId,
            final UUID employmentId, final ProcessRequestDTO<UpdateEmploymentDTO> request)
            throws DataNotFoundException {
        OrganizationsCommandServiceImpl.requireRole(organizationsService, organizationId,
                OrganizationsCommandServiceImpl.ADMIN_ROLES);
        return processStarter.startProcess(UpdateEmployeeProcess.class, request,
                variables(organizationId, employmentId));
    }

    @Override
    public void remove(final UUID organizationId, final UUID employmentId)
            throws DataNotFoundException {
        OrganizationsCommandServiceImpl.requireRole(organizationsService, organizationId,
                OrganizationsCommandServiceImpl.ADMIN_ROLES);
        processStarter.startProcess(RemoveEmployeeProcess.class,
                variables(organizationId, employmentId));
    }

    private static Map<String, Object> variables(final UUID organizationId,
            final UUID employmentId) {
        return Map.of(OrganizationProcessConstants.ORGANIZATION_ID, organizationId,
                ProcessConstants.ENTITY_ID, employmentId);
    }
}
