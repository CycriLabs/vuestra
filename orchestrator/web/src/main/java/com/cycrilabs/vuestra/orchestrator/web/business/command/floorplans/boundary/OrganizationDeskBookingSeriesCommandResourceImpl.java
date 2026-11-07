package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.OrganizationDeskBookingSeriesCommandResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationDeskBookingSeriesCommandResourceImpl
        implements OrganizationDeskBookingSeriesCommandResource {
    private final DeskBookingsCommandService service;

    @Override
    public ProcessResponseDTO<DeskBookingSeriesDTO> create(final UUID organizationId,
            final ProcessRequestDTO<CreateDeskBookingSeriesDTO> request) {
        return FloorPlanErrors.answer(() -> service.createSeries(organizationId, request));
    }
}
