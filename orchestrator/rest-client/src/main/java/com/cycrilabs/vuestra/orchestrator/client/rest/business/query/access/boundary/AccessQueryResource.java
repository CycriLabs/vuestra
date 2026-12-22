package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.access.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Role administration; 403 without the permission {@code access.roles.manage}. The principals
 * for sharing entities are available to every user.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccessQueryResource {
    /**
     * The permissions roles can grant, sorted by key.
     */
    @GET
    @Path("permissions")
    ListDTO<PermissionDefinition> readPermissions();

    /**
     * All roles: system roles first, then by name.
     */
    @GET
    @Path("roles")
    ListDTO<RoleDTO> readRoles();

    /**
     * A role; 404 if there is no such role.
     */
    @GET
    @Path("roles/{id}")
    RoleDTO readRole(@PathParam("id") final UUID id);

    /**
     * The persons a role is assigned to, oldest assignment first; 404 if there is no such role.
     */
    @GET
    @Path("roles/{id}/members")
    ListDTO<RoleMemberDTO> readRoleMembers(@PathParam("id") final UUID id);

    /**
     * Persons and organizations to share entities with: the user's active organizations and
     * colleagues matching the search, any other person only by exact email.
     */
    @GET
    @Path("principals")
    ListDTO<PrincipalDTO> searchPrincipals(@QueryParam("search") final String search);
}
