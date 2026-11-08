package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;

/**
 * How the floor plans of an organization are used; for its admins and owners (HTTP 403
 * otherwise). Ranges that end before they start or are too long are rejected with HTTP 400
 * {@code VALIDATION_ERROR} and the code {@code ANALYTICS_RANGE_INVALID}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskAnalyticsQueryResource {
    /**
     * Read the booked against bookable desk slots per day and floor plan, summed per weekday,
     * and the bookings of today and the current week. At most 366 days.
     *
     * @param organizationId The organization ID
     * @param from The first day
     * @param to The last day
     * @param floorPlanId Only this floor plan, if given
     * @param type The type of the desks, e.g. parking spaces; desks if missing. Meeting rooms
     *         count booked against bookable quarter hours within the opening hours.
     * @return The occupancy
     */
    @GET
    @Path("occupancy")
    OccupancyDTO readOccupancy(@PathParam("id") final UUID organizationId,
            @QueryParam("from") @NotNull final LocalDate from,
            @QueryParam("to") @NotNull final LocalDate to,
            @QueryParam("floorPlan") final UUID floorPlanId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Export the occupancy per day and floor plan as CSV. Columns: date, floor plan, booked
     * slots, bookable slots and occupancy in percent.
     *
     * @return UTF-8 CSV with byte order mark, as attachment
     */
    @GET
    @Path("occupancy/export")
    @Produces("text/csv")
    Response exportOccupancy(@PathParam("id") final UUID organizationId,
            @QueryParam("from") @NotNull final LocalDate from,
            @QueryParam("to") @NotNull final LocalDate to,
            @QueryParam("floorPlan") final UUID floorPlanId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Read who booked a desk of the type on which days, at most 93 days. Organizations can turn the
     * report off: HTTP 400 {@code VALIDATION_ERROR} with the code {@code PRESENCE_REPORT_DISABLED}.
     *
     * @return The presence report
     */
    @GET
    @Path("presence")
    PresenceReportDTO readPresenceReport(@PathParam("id") final UUID organizationId,
            @QueryParam("from") @NotNull final LocalDate from,
            @QueryParam("to") @NotNull final LocalDate to,
            @QueryParam("floorPlan") final UUID floorPlanId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Export the presence report as CSV, one row per person and one column per day with the
     * slot and desk of the bookings.
     *
     * @return UTF-8 CSV with byte order mark, as attachment
     */
    @GET
    @Path("presence/export")
    @Produces("text/csv")
    Response exportPresenceReport(@PathParam("id") final UUID organizationId,
            @QueryParam("from") @NotNull final LocalDate from,
            @QueryParam("to") @NotNull final LocalDate to,
            @QueryParam("floorPlan") final UUID floorPlanId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);
}
