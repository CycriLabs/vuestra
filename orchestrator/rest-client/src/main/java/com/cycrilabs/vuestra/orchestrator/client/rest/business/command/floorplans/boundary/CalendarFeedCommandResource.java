package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CalendarFeedCommandResource {
    /**
     * Create the calendar feed of the current person, or replace its token; the previous feed
     * URL stops working. The token is only returned here: the feed is served at
     * {@code public/calendar/feeds/{token}.ics}.
     */
    @POST
    ProcessResponseDTO<CalendarFeedDTO> regenerate();

    /**
     * Delete the calendar feed of the current person; its URL stops working.
     */
    @DELETE
    void revoke();
}
