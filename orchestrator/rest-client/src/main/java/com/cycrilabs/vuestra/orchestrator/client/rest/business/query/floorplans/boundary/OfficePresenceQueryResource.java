package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OfficePresenceQueryResource {
    /**
     * Read who is in the office of an organization of the current person on a date: per floor
     * plan the booked desks per half day and, unless the organization hides booker names from
     * the current person, the bookings with their persons.
     *
     * @param organizationId The organization ID
     * @param date The date
     * @return The office presence
     */
    @GET
    OfficePresenceDTO read(@PathParam("id") final UUID organizationId,
            @QueryParam("date") @NotNull final LocalDate date);
}
