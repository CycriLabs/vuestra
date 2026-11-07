package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationTeamsQueryResource {
    /**
     * Get the teams of an organization of the current person with their number of members,
     * ordered by name; other organizations are reported as HTTP 404.
     *
     * @param organizationId The organization ID
     * @return List of teams, without members
     */
    @GET
    ListDTO<TeamDTO> read(@PathParam("id") final UUID organizationId);

    /**
     * Get a team with its members, ordered by name.
     *
     * @param organizationId The organization ID
     * @param teamId The team ID
     * @return The team
     */
    @GET
    @Path("{teamId}")
    TeamDTO read(@PathParam("id") final UUID organizationId,
            @PathParam("teamId") final UUID teamId);
}
