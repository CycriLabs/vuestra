package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.OrganizationDeskBookingsCommandResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationDeskBookingsCommandResourceImpl
        implements OrganizationDeskBookingsCommandResource {
    private final DeskBookingsCommandService service;

    @Override
    public ProcessResponseDTO<DeskBookingDTO> create(final UUID organizationId,
            final ProcessRequestDTO<CreateDeskBookingDTO> request) {
        return FloorPlanErrors.answer(() -> service.create(organizationId, request));
    }
}
