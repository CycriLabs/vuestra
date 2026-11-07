package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;

/**
 * Desk booking series of the current person, or of organizations the current person
 * administrates; other series are answered with HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskBookingSeriesQueryResource {
    /**
     * Get a series with its occurrences.
     *
     * @param seriesId The series ID
     * @return The series
     */
    @GET
    @Path("{seriesId}")
    DeskBookingSeriesDTO read(@PathParam("seriesId") final UUID seriesId);

    /**
     * Get a series as iCalendar file with one recurring all-day event; dates without an
     * occurrence are excluded.
     *
     * @param seriesId The series ID
     * @return The calendar, as attachment
     */
    @GET
    @Path("{seriesId}/calendar")
    @Produces("text/calendar")
    Response readCalendar(@PathParam("seriesId") final UUID seriesId);
}
