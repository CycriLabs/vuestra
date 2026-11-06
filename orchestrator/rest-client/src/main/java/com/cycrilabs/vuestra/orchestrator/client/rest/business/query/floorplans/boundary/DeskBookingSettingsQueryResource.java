package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;

/**
 * Desk booking settings of an organization of the current person; other organizations are
 * reported as HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskBookingSettingsQueryResource {
    /**
     * Get the desk booking settings of the organization, or the defaults if it has none.
     *
     * @param organizationId The organization ID
     * @return The settings
     */
    @GET
    DeskBookingSettingsDTO read(@PathParam("id") final UUID organizationId);
}
