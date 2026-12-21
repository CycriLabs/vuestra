package com.cycrilabs.vuestra.access.core.permissions.control;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.AccessPermissions;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;

@ApplicationScoped
class AccessPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(new PermissionDefinition(AccessPermissions.ROLES_MANAGE,
                AccessPermissions.MODULE, "Manage roles and assign them to persons"));
    }
}
