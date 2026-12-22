package com.cycrilabs.vuestra.acl.ext.entity;

import java.util.Objects;

/**
 * A permission granted to a principal, i.e. the content of an ACL entry.
 *
 * @param principal
 *         the person or organization
 * @param permission
 *         the granted permission
 */
public record Grant(Principal principal, Permission permission) {
    public Grant {
        Objects.requireNonNull(principal, "principal");
        Objects.requireNonNull(permission, "permission");
    }
}
