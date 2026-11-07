package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CalendarFeedQueryResource {
    /**
     * Get whether the current person has a calendar feed, and since when its token exists. The
     * token itself is only returned when it is created.
     */
    @GET
    CalendarFeedDTO readMine();
}
