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
public interface DeskBookingSeriesCommandResource {
    /**
     * Cancel the upcoming occurrences of a series that can still be cancelled: own ones until
     * the cancellation cutoff, all of them for admins and owners of the organization. Series of
     * others are reported as HTTP 404.
     *
     * @param seriesId The series ID
     */
    @DELETE
    @Path("{seriesId}")
    void cancel(@PathParam("seriesId") final UUID seriesId);
}
