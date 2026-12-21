package com.cycrilabs.vuestra.access.core.permissions.control;

import java.util.Comparator;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;

/**
 * All permissions declared by the modules through their {@link PermissionProvider}.
 */
@ApplicationScoped
public class PermissionCatalog {
    private final List<PermissionDefinition> permissions;

    PermissionCatalog(final Instance<PermissionProvider> providers) {
        permissions = providers.stream()
                .flatMap(provider -> provider.permissions().stream())
                .sorted(Comparator.comparing(PermissionDefinition::key))
                .toList();
    }

    public List<PermissionDefinition> permissions() {
        return permissions;
    }
}
