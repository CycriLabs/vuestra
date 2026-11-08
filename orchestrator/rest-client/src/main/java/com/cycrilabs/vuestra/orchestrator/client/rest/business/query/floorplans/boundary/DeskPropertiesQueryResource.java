package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskPropertiesQueryResource {
    /**
     * Get the properties of the desks of a type of an organization of the current person,
     * ordered by their position; other organizations are reported as HTTP 404. Each type has its
     * own properties, e.g. a charging station for parking spaces.
     *
     * @param organizationId The organization ID
     * @param type The type of the desks; desks if missing
     * @return The property definitions
     */
    @GET
    List<PropertyDefinitionDTO> read(@PathParam("id") final UUID organizationId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);
}
