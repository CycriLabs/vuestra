package com.cycrilabs.vuestra.access.api.permissions.boundary;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;

/**
 * Resolves the permissions a person holds through their roles.
 */
public interface PermissionsService {
    /**
     * The permission keys of all roles that apply to the person: the roles for everybody and the
     * roles assigned to the person. A person whose email is one of the configured initial
     * administrators is assigned the administrator role first.
     *
     * @param personId the person
     * @param email    the email of the person's login, or {@code null}
     */
    Set<String> resolve(UUID personId, String email);

    /**
     * All permissions declared by the modules, sorted by key.
     */
    List<PermissionDefinition> catalog();
}
