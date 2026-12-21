package com.cycrilabs.vuestra.access.core.permissions.control;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;

/**
 * The rules that turn roles into permissions.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class PermissionResolution {
    /**
     * The union of the permissions of the roles; a role with all permissions grants every
     * permission of the catalog.
     */
    static Set<String> permissions(final Collection<Role> roles,
            final List<PermissionDefinition> catalog) {
        final Set<String> permissions = new HashSet<>();
        for (final Role role : roles) {
            if (role.isAllPermissions()) {
                catalog.forEach(permission -> permissions.add(permission.key()));
            } else {
                permissions.addAll(role.getPermissions());
            }
        }
        return permissions;
    }

    /**
     * Whether the email is one of the configured initial administrators, ignoring case and
     * surrounding whitespace.
     */
    static boolean isInitialAdministrator(final String email,
            final Collection<String> administrators) {
        if (email == null || email.isBlank()) {
            return false;
        }
        final String normalized = normalize(email);
        return administrators.stream().map(PermissionResolution::normalize)
                .anyMatch(normalized::equals);
    }

    static boolean holds(final Collection<Role> roles, final String code) {
        return roles.stream().anyMatch(role -> code.equals(role.getCode()));
    }

    private static String normalize(final String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
