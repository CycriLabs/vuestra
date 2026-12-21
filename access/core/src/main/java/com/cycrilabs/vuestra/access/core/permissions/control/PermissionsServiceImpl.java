package com.cycrilabs.vuestra.access.core.permissions.control;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionsService;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.core.roles.boundary.RolesRepository;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@ApplicationScoped
public class PermissionsServiceImpl implements PermissionsService {
    private final RolesRepository repository;
    private final PermissionCatalog catalog;
    private final AccessConfig config;

    @Override
    @Transactional
    public Set<String> resolve(final UUID personId, final String email) {
        List<Role> roles = repository.findEffective(personId);
        if (!PermissionResolution.holds(roles, Role.ADMINISTRATOR)
                && PermissionResolution.isInitialAdministrator(email,
                config.initialAdministrators().orElse(List.of()))) {
            Log.infof("Assigning the %s role to the initial administrator %s",
                    Role.ADMINISTRATOR, email);
            repository.assignIfAbsent(Role.ADMINISTRATOR, personId, email);
            roles = repository.findEffective(personId);
        }
        return PermissionResolution.permissions(roles, catalog.permissions());
    }

    @Override
    public List<PermissionDefinition> catalog() {
        return catalog.permissions();
    }
}
