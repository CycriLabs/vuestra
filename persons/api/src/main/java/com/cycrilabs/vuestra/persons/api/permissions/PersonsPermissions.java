package com.cycrilabs.vuestra.persons.api.permissions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the persons module, granted through roles and checked with
 * {@code @RolesAllowed}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PersonsPermissions {
    public static final String MODULE = "persons";

    public static final String PERSONS_CREATE = "persons.create";
}
