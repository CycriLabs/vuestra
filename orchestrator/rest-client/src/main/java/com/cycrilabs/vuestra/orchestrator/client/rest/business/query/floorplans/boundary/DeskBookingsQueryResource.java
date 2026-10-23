package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.time.LocalDate;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskBookingsQueryResource {
    /**
     * Get the bookings of the current person across organizations, ordered by date and slot.
     *
     * @param from Only bookings on or after this date; today if not given
     * @return List of bookings
     */
    @GET
    @Path("mine")
    ListDTO<DeskBookingDTO> readMine(@QueryParam("from") final LocalDate from);
}
