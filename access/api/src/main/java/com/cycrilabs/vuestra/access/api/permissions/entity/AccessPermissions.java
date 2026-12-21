package com.cycrilabs.vuestra.access.api.permissions.entity;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the access module itself.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessPermissions {
    public static final String MODULE = "access";

    public static final String ROLES_MANAGE = "access.roles.manage";
}
