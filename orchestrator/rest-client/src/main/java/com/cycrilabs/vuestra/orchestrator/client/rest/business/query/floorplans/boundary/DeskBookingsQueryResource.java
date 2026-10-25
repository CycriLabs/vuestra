package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskBookingsQueryResource {
    /**
     * Get the bookings of the current person across organizations. Upcoming bookings and
     * bookings without status are ordered by date and slot, completed ones newest first.
     *
     * @param requestParams Date range or status, filters and paging; without status and range,
     *         the bookings of today and later
     * @return Page of bookings with the total count
     */
    @GET
    @Path("mine")
    ListDTO<DeskBookingDTO> readMine(
            @BeanParam @Valid final DeskBookingsRequestParamDTO requestParams);
}
