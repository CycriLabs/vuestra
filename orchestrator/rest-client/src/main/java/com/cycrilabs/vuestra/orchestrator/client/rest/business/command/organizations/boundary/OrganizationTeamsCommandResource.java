package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddTeamMembersDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.SaveTeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;

/**
 * Commands on the teams of an organization; require the role admin or owner. Errors are answered
 * as for {@link OrganizationsCommandResource}; violated rules with HTTP 400
 * {@code VALIDATION_ERROR} and the codes {@code TEAM_NAME_DUPLICATE},
 * {@code TEAM_MEMBER_NOT_EMPLOYED} or {@code TEAM_IN_USE} in the details.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationTeamsCommandResource {
    /**
     * Create a team; names are unique per organization, ignoring case.
     *
     * @param organizationId The organization ID
     * @param request Name and description
     * @return The created team
     */
    @POST
    ProcessResponseDTO<TeamDTO> create(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<SaveTeamDTO> request);

    /**
     * Replace name and description of a team.
     *
     * @param organizationId The organization ID
     * @param teamId The team ID
     * @param request Name and description
     * @return The updated team with its members
     */
    @PUT
    @Path("{teamId}")
    ProcessResponseDTO<TeamDTO> update(@PathParam("id") final UUID organizationId,
            @PathParam("teamId") final UUID teamId,
            @NotNull @Valid final ProcessRequestDTO<SaveTeamDTO> request);

    /**
     * Delete a team; its members stay employed. Teams that restrict floor plans or desks are
     * rejected with {@code TEAM_IN_USE}, one detail per use.
     *
     * @param organizationId The organization ID
     * @param teamId The team ID
     */
    @DELETE
    @Path("{teamId}")
    void delete(@PathParam("id") final UUID organizationId,
            @PathParam("teamId") final UUID teamId);

    /**
     * Add active employments of the organization to a team; members are skipped.
     *
     * @param organizationId The organization ID
     * @param teamId The team ID
     * @param request The employments to add
     * @return The team with its members
     */
    @POST
    @Path("{teamId}/members")
    ProcessResponseDTO<TeamDTO> addMembers(@PathParam("id") final UUID organizationId,
            @PathParam("teamId") final UUID teamId,
            @NotNull @Valid final ProcessRequestDTO<AddTeamMembersDTO> request);

    /**
     * Remove an employment from a team; nothing happens if it is no member.
     *
     * @param organizationId The organization ID
     * @param teamId The team ID
     * @param employmentId The employment ID
     */
    @DELETE
    @Path("{teamId}/members/{employmentId}")
    void removeMember(@PathParam("id") final UUID organizationId,
            @PathParam("teamId") final UUID teamId,
            @PathParam("employmentId") final UUID employmentId);
}
