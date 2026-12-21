package com.cycrilabs.vuestra.access.core.roles.control;

import java.text.Normalizer;
import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.access.api.roles.boundary.InvalidRoleRequestException;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;

/**
 * The rules for changing roles and their assignments.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class RoleRules {
    /**
     * The code of a role with the name: lower case ASCII letters and digits separated by
     * dashes, e.g. {@code project-leads} for "Project leads".
     */
    static String code(final String name) throws InvalidRoleRequestException {
        final String ascii = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        final String code = ascii.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+)|(-+$)", "");
        if (code.isEmpty()) {
            throw new InvalidRoleRequestException(
                    "The name of a role needs at least one letter or digit.");
        }
        return code;
    }

    /**
     * Requires every permission to be in the catalog.
     */
    static void requireKnown(final Collection<String> permissions,
            final Set<String> catalog) throws InvalidRoleRequestException {
        final Set<String> unknown = new TreeSet<>(permissions);
        unknown.removeAll(catalog);
        if (!unknown.isEmpty()) {
            throw new InvalidRoleRequestException(
                    "Unknown permissions: " + String.join(", ", unknown) + ".");
        }
    }

    static void requireRenamable(final Role role, final String name)
            throws InvalidRoleRequestException {
        if (role.isSystem() && !role.getName().equals(name.strip())) {
            throw new InvalidRoleRequestException("System roles cannot be renamed.");
        }
    }

    static void requireDeletable(final Role role) throws InvalidRoleRequestException {
        if (role.isSystem()) {
            throw new InvalidRoleRequestException("System roles cannot be deleted.");
        }
    }

    static void requireAssignable(final Role role) throws InvalidRoleRequestException {
        if (role.isDefaultForAll()) {
            throw new InvalidRoleRequestException(
                    "The role applies to every person and cannot be assigned.");
        }
    }

    /**
     * Keeps at least one administrator, so that roles can still be managed.
     *
     * @param assignments the number of assignments of the role, including the one to remove
     */
    static void requireUnassignable(final Role role, final long assignments)
            throws InvalidRoleRequestException {
        if (Role.ADMINISTRATOR.equals(role.getCode()) && assignments <= 1) {
            throw new InvalidRoleRequestException("The last administrator cannot be removed.");
        }
    }
}
