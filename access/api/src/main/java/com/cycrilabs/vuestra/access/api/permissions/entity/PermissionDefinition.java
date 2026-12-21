package com.cycrilabs.vuestra.access.api.permissions.entity;

/**
 * A permission a module declares: roles grant it, and services check it with
 * {@code @RolesAllowed(key)}.
 *
 * @param key         unique key, prefixed with the module, e.g. {@code projects.create}
 * @param module      the declaring module, e.g. {@code projects}
 * @param description what the permission allows, for the role administration
 */
public record PermissionDefinition(String key, String module, String description) {
}
