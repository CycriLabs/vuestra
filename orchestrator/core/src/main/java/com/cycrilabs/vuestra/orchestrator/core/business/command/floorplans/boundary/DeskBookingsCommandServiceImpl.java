package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CancelDeskBookingProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CancelDeskBookingSeriesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CreateDeskBookingProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CreateDeskBookingSeriesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.FloorPlanProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.UpdateDeskBookingProcess;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks membership, respectively that the booking is one of the current person, before starting
 * a process, because a process reports every error as validation error.
 */
@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsCommandServiceImpl implements DeskBookingsCommandService {
    private final ProcessStarter processStarter;
    private final OrganizationsService organizationsService;
    private final FloorPlansService floorPlansService;
    private final DeskBookingSeriesService deskBookingSeriesService;

    @Override
    public ProcessResponseDTO<DeskBookingDTO> create(final UUID organizationId,
            final ProcessRequestDTO<CreateDeskBookingDTO> request) throws DataNotFoundException {
        organizationsService.read(organizationId);
        return processStarter.startProcess(CreateDeskBookingProcess.class, request,
                Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId));
    }

    @Override
    public void cancel(final UUID bookingId) throws DataNotFoundException {
        floorPlansService.readBooking(bookingId);
        processStarter.startProcess(CancelDeskBookingProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, bookingId));
    }

    @Override
    public ProcessResponseDTO<DeskBookingDTO> update(final UUID bookingId,
            final ProcessRequestDTO<UpdateDeskBookingDTO> request) throws DataNotFoundException {
        floorPlansService.readBooking(bookingId);
        return processStarter.startProcess(UpdateDeskBookingProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, bookingId));
    }

    @Override
    public ProcessResponseDTO<DeskBookingSeriesDTO> createSeries(final UUID organizationId,
            final ProcessRequestDTO<CreateDeskBookingSeriesDTO> request)
            throws DataNotFoundException {
        organizationsService.read(organizationId);
        return processStarter.startProcess(CreateDeskBookingSeriesProcess.class, request,
                Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId));
    }

    @Override
    public void cancelSeries(final UUID seriesId) throws DataNotFoundException {
        deskBookingSeriesService.readSeries(seriesId);
        processStarter.startProcess(CancelDeskBookingSeriesProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, seriesId));
    }
}
