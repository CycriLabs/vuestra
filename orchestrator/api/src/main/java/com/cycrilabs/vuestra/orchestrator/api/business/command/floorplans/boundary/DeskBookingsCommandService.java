package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Desk bookings of the current person. Organizations the person is not employed by, desks of
 * other organizations and bookings of others raise a {@link DataNotFoundException} before any
 * process is started; violated booking rules are validation errors.
 */
public interface DeskBookingsCommandService {
    ProcessResponseDTO<DeskBookingDTO> create(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<CreateDeskBookingDTO> request)
            throws DataNotFoundException;

    void cancel(@NotNull final UUID bookingId) throws DataNotFoundException;
}
