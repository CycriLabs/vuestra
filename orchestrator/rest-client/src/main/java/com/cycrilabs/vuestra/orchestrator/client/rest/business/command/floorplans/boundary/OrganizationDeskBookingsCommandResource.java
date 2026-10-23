package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationDeskBookingsCommandResource {
    /**
     * Book a desk of the organization for the current person. Violated booking rules are rejected
     * with HTTP 400 {@code VALIDATION_ERROR} and their codes as details, e.g.
     * {@code DESK_ALREADY_BOOKED}, {@code PERSON_ALREADY_BOOKED}, {@code DESK_INACTIVE},
     * {@code DATE_IN_PAST}, {@code OUTSIDE_BOOKING_WINDOW} or {@code DESK_BOOKING_NOT_EMPLOYED}.
     *
     * @param organizationId The organization ID
     * @param request Desk, date and slot
     * @return The booking
     */
    @POST
    ProcessResponseDTO<DeskBookingDTO> create(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<CreateDeskBookingDTO> request);
}
