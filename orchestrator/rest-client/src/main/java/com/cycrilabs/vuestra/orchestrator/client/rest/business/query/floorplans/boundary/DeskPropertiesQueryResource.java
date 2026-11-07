package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskPropertiesQueryResource {
    /**
     * Get the desk properties of an organization of the current person, ordered by their
     * position; other organizations are reported as HTTP 404.
     *
     * @param organizationId The organization ID
     * @return The property definitions
     */
    @GET
    List<PropertyDefinitionDTO> read(@PathParam("id") final UUID organizationId);
}
