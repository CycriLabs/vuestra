package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;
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

    /**
     * Moves a booking of the current person, or of an organization the current person
     * administrates, to another desk, date or slot.
     */
    ProcessResponseDTO<DeskBookingDTO> update(@NotNull final UUID bookingId,
            @NotNull @Valid final ProcessRequestDTO<UpdateDeskBookingDTO> request)
            throws DataNotFoundException;

    /**
     * Books a desk of the organization as a recurring series; dates that violate a booking rule
     * are skipped.
     */
    ProcessResponseDTO<DeskBookingSeriesDTO> createSeries(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<CreateDeskBookingSeriesDTO> request)
            throws DataNotFoundException;

    /**
     * Cancels the upcoming occurrences of a series that can still be cancelled.
     */
    void cancelSeries(@NotNull final UUID seriesId) throws DataNotFoundException;
}
