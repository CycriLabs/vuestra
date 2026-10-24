package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Floor plans of an organization of the current person; other organizations and their floor
 * plans are reported as HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FloorPlansQueryResource {
    /**
     * Get the floor plans of the organization, with their floors and number of desks but without
     * layout and desks.
     *
     * @param organizationId The organization ID
     * @return List of floor plans
     */
    @GET
    ListDTO<FloorPlanDTO> read(@PathParam("id") final UUID organizationId);

    /**
     * Get a floor plan with layout and desks.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @return The floor plan
     */
    @GET
    @Path("{floorPlanId}")
    FloorPlanDTO read(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId);
}
