package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.DeskBookingRemindersDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskBookingsCommandResource {
    /**
     * Cancel a booking of the current person; bookings of others are reported as HTTP 404, past
     * bookings are rejected with HTTP 400 {@code VALIDATION_ERROR} ({@code DATE_IN_PAST}).
     *
     * @param bookingId The booking ID
     */
    @DELETE
    @Path("{bookingId}")
    void cancel(@PathParam("bookingId") final UUID bookingId);

    /**
     * Move a booking to another desk of its organization, date or slot. The change is checked
     * like a new booking, without the booking itself; violations are rejected with HTTP 400
     * {@code VALIDATION_ERROR} and their codes, e.g. {@code DESK_ALREADY_BOOKED} or
     * {@code DESK_BOOKING_NOT_UPCOMING}. Own bookings follow the cancellation cutoff of their
     * original date; an occurrence of a series leaves the series.
     *
     * @param bookingId The booking ID
     * @param request The new desk, date and slot
     * @return The changed booking
     */
    @PUT
    @Path("{bookingId}")
    ProcessResponseDTO<DeskBookingDTO> update(@PathParam("bookingId") final UUID bookingId,
            @NotNull @Valid final ProcessRequestDTO<UpdateDeskBookingDTO> request);

    /**
     * Notifies the bookers of the desks booked for tomorrow and answers with the result. Called
     * once a day by the desk-booking-reminders batch job; each booking is reminded once.
     */
    @POST
    @Path("reminders")
    DeskBookingRemindersDTO remind();
}
