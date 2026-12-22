package com.cycrilabs.vuestra.acl.ext.entity;

import java.util.EnumSet;
import java.util.Set;

/**
 * Permission on an access controlled entity. Each permission includes the ones before it.
 */
public enum Permission {
    /**
     * See the entity.
     */
    READ,
    /**
     * Change the entity.
     */
    WRITE,
    /**
     * Share the entity, change its visibility, transfer its ownership and delete it.
     */
    MANAGE;

    /**
     * Whether this permission includes the given one.
     */
    public boolean includes(final Permission other) {
        return compareTo(other) >= 0;
    }

    /**
     * This permission and all permissions that include it.
     */
    public Set<Permission> andAbove() {
        return EnumSet.range(this, MANAGE);
    }

    /**
     * The higher of both permissions; {@code null} stands for no permission.
     */
    public static Permission highest(final Permission first, final Permission second) {
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }
        return first.includes(second) ? first : second;
    }
}
