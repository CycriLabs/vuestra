package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.access.boundary;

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

import com.cycrilabs.vuestra.access.api.roles.entity.CreateRoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.UpdateRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.access.entity.AssignRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;

/**
 * Role administration, called directly without a process; 403 without the permission
 * {@code access.roles.manage}. Rule violations are answered with 400, names already taken with
 * 409, unknown roles, persons and assignments with 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccessCommandResource {
    /**
     * Creates a role; its code is derived from the name. Rejected if a permission is not in the
     * catalog.
     */
    @POST
    @Path("roles")
    RoleDTO createRole(@NotNull @Valid final CreateRoleDTO request);

    /**
     * Changes name, description and permissions of a role. System roles keep their name, and a
     * role with all permissions ignores the permissions.
     */
    @PUT
    @Path("roles/{id}")
    RoleDTO updateRole(@PathParam("id") final UUID id,
            @NotNull @Valid final UpdateRoleDTO request);

    /**
     * Deletes a role with its assignments; rejected for system roles.
     */
    @DELETE
    @Path("roles/{id}")
    void deleteRole(@PathParam("id") final UUID id);

    /**
     * Assigns a role to a person; assigning it again changes nothing. Rejected for roles that
     * apply to every person.
     */
    @POST
    @Path("roles/{id}/members")
    RoleMemberDTO assignRole(@PathParam("id") final UUID id,
            @NotNull @Valid final AssignRoleDTO request);

    /**
     * Removes a role from a person; rejected for the last administrator.
     */
    @DELETE
    @Path("roles/{id}/members/{personId}")
    void unassignRole(@PathParam("id") final UUID id,
            @PathParam("personId") final UUID personId);
}
