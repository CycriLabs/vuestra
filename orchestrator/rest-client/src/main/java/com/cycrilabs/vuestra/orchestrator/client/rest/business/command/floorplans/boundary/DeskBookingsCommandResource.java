package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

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
}
