package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

/**
 * Personal calendar feeds that calendar apps subscribe to without signing in; the token in the
 * URL is the secret. A root resource of its own, because the resource locators of
 * {@code business/query} require an authenticated user.
 */
@Path("public/calendar/feeds")
public interface CalendarFeedsResource {
    /**
     * Get the desk bookings from today on of the person the feed belongs to, across
     * organizations, as iCalendar; 404 if no feed has the token.
     *
     * @param token The token of the feed
     */
    @GET
    @Path("{token}.ics")
    @Produces("text/calendar")
    Response read(@PathParam("token") final String token);
}
