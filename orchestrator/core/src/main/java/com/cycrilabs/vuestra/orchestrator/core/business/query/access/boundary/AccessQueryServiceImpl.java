package com.cycrilabs.vuestra.orchestrator.core.business.query.access.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionsService;
import com.cycrilabs.vuestra.access.api.permissions.entity.AccessPermissions;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.api.roles.boundary.RolesService;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary.AccessQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.access.control.RoleMembers;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
@RolesAllowed(AccessPermissions.ROLES_MANAGE)
public class AccessQueryServiceImpl implements AccessQueryService {
    private final PermissionsService permissionsService;
    private final RolesService rolesService;
    private final RoleMembers roleMembers;

    @Override
    public ListDTO<PermissionDefinition> readPermissions() {
        return list(permissionsService.catalog());
    }

    @Override
    public ListDTO<RoleDTO> readRoles() {
        return list(rolesService.read());
    }

    @Override
    public RoleDTO readRole(final UUID id) throws DataNotFoundException {
        return rolesService.read(id);
    }

    @Override
    public ListDTO<RoleMemberDTO> readRoleMembers(final UUID id) throws DataNotFoundException {
        return list(roleMembers.toMembers(rolesService.readAssignments(id)));
    }

    private static <T> ListDTO<T> list(final List<T> data) {
        return new ListDTO<>(data, (long) data.size());
    }
}
