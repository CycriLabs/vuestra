package com.cycrilabs.vuestra.access.api.permissions.boundary;

import java.util.List;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;

/**
 * Declares the permissions of a module. Each module that checks permissions provides one
 * application-scoped bean of this type; together they form the permission catalog.
 */
public interface PermissionProvider {
    List<PermissionDefinition> permissions();
}
