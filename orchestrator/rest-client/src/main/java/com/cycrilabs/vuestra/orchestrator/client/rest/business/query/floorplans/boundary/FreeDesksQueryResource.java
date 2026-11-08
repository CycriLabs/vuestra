package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FreeDesksQueryResource {
    /**
     * Search the free desks of a type of all floor plans of an organization of the current person
     * for a slot on a date. Desks are left out if they are inactive, booked or restricted to teams
     * the person is no member of, or if their floor plan does not book on the weekday, is closed or
     * reached its capacity cap. Further query parameters {@code prop.<key>=<value>} filter on the
     * desk properties.
     * <p>
     * Ordered by floor plan name, floor and desk number. Dates in the past and, for the own
     * search, beyond the booking window are rejected with HTTP 400 {@code VALIDATION_ERROR} and
     * the codes {@code DATE_IN_PAST} or {@code OUTSIDE_BOOKING_WINDOW}, invalid filters with
     * {@code PROPERTY_FILTER_INVALID}.
     *
     * @param organizationId The organization ID
     * @param date The date
     * @param slot The slot; required for desks and parking spaces
     * @param personId The person to search for, e.g. an employee an admin books for; the
     *         current person if missing. Other persons require the role admin or owner (HTTP 403
     *         otherwise).
     * @param type The type of the desks, e.g. parking spaces; desks if missing. The property
     *         filters refer to the properties of this type.
     * @param startTime The start of the time range, required for meeting rooms instead of the
     *         slot; rooms are free if no booking overlaps the range and the range lies within
     *         the opening hours of their floor plan ({@code ROOM_TIME_REQUIRED},
     *         {@code ROOM_TIME_INVALID} or {@code OUTSIDE_OPENING_HOURS} otherwise)
     * @param endTime The end of the time range, for meeting rooms
     * @param minCapacity The minimal capacity of meeting rooms, if given
     * @return The free desks
     */
    @GET
    List<FreeDeskDTO> read(@PathParam("id") final UUID organizationId,
            @QueryParam("date") @NotNull final LocalDate date,
            @QueryParam("slot") final DeskBookingSlot slot,
            @QueryParam("personId") final UUID personId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type,
            @QueryParam("startTime") final LocalTime startTime,
            @QueryParam("endTime") final LocalTime endTime,
            @QueryParam("minCapacity") @Min(1) final Integer minCapacity);
}
