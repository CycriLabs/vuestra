package com.cycrilabs.vuestra.persons.core.permissions;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.persons.api.permissions.PersonsPermissions;

@ApplicationScoped
class PersonsPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(new PermissionDefinition(PersonsPermissions.PERSONS_CREATE,
                PersonsPermissions.MODULE, "Create persons"));
    }
}
