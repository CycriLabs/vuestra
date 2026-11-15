package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingRemindersService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.DeskBookingRemindersDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsCommandResourceImpl implements DeskBookingsCommandResource {
    private final DeskBookingsCommandService service;
    private final DeskBookingRemindersService reminders;

    @Override
    public void cancel(final UUID bookingId) {
        FloorPlanErrors.answer(() -> service.cancel(bookingId));
    }

    @Override
    public ProcessResponseDTO<DeskBookingDTO> update(final UUID bookingId,
            final ProcessRequestDTO<UpdateDeskBookingDTO> request) {
        return FloorPlanErrors.answer(() -> service.update(bookingId, request));
    }

    @Override
    public DeskBookingRemindersDTO remind() {
        return reminders.remind();
    }
}
