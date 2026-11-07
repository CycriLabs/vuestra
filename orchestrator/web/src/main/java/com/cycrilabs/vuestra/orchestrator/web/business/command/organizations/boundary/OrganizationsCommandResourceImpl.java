package com.cycrilabs.vuestra.orchestrator.web.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary.OrganizationsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingSettingsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskPropertiesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.FloorPlansCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.OrganizationDeskBookingSeriesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.OrganizationDeskBookingsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary.OrganizationEmployeesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary.OrganizationTeamsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary.OrganizationsCommandResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateOrganizationDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationsCommandResourceImpl implements OrganizationsCommandResource {
    private final OrganizationEmployeesCommandResource employeesResource;
    private final OrganizationTeamsCommandResource teamsResource;
    private final DeskPropertiesCommandResource deskPropertiesResource;
    private final FloorPlansCommandResource floorPlansResource;
    private final OrganizationDeskBookingsCommandResource deskBookingsResource;
    private final OrganizationDeskBookingSeriesCommandResource deskBookingSeriesResource;
    private final DeskBookingSettingsCommandResource deskBookingSettingsResource;
    private final OrganizationsCommandService service;

    @Override
    public ProcessResponseDTO<OrganizationDTO> create(
            final ProcessRequestDTO<CreateOrganizationDTO> request) {
        try {
            return service.create(request);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @Override
    public ProcessResponseDTO<OrganizationDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateOrganizationDTO> request) {
        try {
            return service.update(id, request);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @Override
    public ProcessResponseDTO<OrganizationDTO> archive(final UUID id) {
        try {
            return service.archive(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @Override
    public ProcessResponseDTO<OrganizationDTO> restore(final UUID id) {
        try {
            return service.restore(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @Override
    public OrganizationEmployeesCommandResource employees() {
        return employeesResource;
    }

    @Override
    public OrganizationTeamsCommandResource teams() {
        return teamsResource;
    }

    @Override
    public DeskPropertiesCommandResource deskProperties() {
        return deskPropertiesResource;
    }

    @Override
    public FloorPlansCommandResource floorPlans() {
        return floorPlansResource;
    }

    @Override
    public OrganizationDeskBookingsCommandResource deskBookings() {
        return deskBookingsResource;
    }

    @Override
    public OrganizationDeskBookingSeriesCommandResource deskBookingSeries() {
        return deskBookingSeriesResource;
    }

    @Override
    public DeskBookingSettingsCommandResource deskBookingSettings() {
        return deskBookingSettingsResource;
    }
}
