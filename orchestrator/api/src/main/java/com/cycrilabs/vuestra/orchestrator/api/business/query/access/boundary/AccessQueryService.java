package com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Role administration; requires {@code access.roles.manage}.
 */
public interface AccessQueryService {
    /**
     * The permission catalog, sorted by key.
     */
    ListDTO<PermissionDefinition> readPermissions();

    ListDTO<RoleDTO> readRoles();

    RoleDTO readRole(UUID id) throws DataNotFoundException;

    /**
     * The persons the role is assigned to, oldest assignment first.
     */
    ListDTO<RoleMemberDTO> readRoleMembers(UUID id) throws DataNotFoundException;
}
