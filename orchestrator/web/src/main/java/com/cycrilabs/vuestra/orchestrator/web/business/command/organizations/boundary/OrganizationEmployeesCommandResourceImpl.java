package com.cycrilabs.vuestra.orchestrator.web.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary.OrganizationEmployeesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary.OrganizationEmployeesCommandResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddEmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationEmployeesCommandResourceImpl
        implements OrganizationEmployeesCommandResource {
    private final OrganizationEmployeesCommandService service;

    @Override
    public ProcessResponseDTO<EmployeeDTO> add(final UUID organizationId,
            final ProcessRequestDTO<AddEmployeeDTO> request) {
        try {
            return service.add(organizationId, request);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @Override
    public ProcessResponseDTO<EmployeeDTO> update(final UUID organizationId,
            final UUID employmentId, final ProcessRequestDTO<UpdateEmploymentDTO> request) {
        try {
            return service.update(organizationId, employmentId, request);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @Override
    public void remove(final UUID organizationId, final UUID employmentId) {
        try {
            service.remove(organizationId, employmentId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }
}
