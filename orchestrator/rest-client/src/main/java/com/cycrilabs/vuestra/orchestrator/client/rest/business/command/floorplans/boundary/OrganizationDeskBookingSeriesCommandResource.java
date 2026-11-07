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
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationDeskBookingSeriesCommandResource {
    /**
     * Book a desk of the organization as a recurring series. The dates that violate a booking
     * rule are skipped and returned in {@code skipped}; if no date can be booked, the request is
     * rejected with HTTP 400 {@code VALIDATION_ERROR} ({@code SERIES_HAS_NO_VALID_OCCURRENCE}).
     * An invalid series is rejected with its codes, e.g. {@code RECURRING_BOOKINGS_DISABLED},
     * {@code SERIES_OUTSIDE_HORIZON} or {@code SERIES_WEEKDAYS_REQUIRED}.
     *
     * @param organizationId The organization ID
     * @param request Desk, slot and recurrence
     * @return The series with its occurrences and the skipped dates
     */
    @POST
    ProcessResponseDTO<DeskBookingSeriesDTO> create(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<CreateDeskBookingSeriesDTO> request);
}
