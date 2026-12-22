package com.cycrilabs.vuestra.acl.ext.entity;

/**
 * An entity protected by ownership, visibility and ACL entries. Implementing entities map the
 * attributes {@value #OWNERSHIP} ({@link Ownership}, embedded) and {@value #VISIBILITY}
 * ({@link Visibility}, stored as string) under exactly these names, and have their own subclass of
 * {@link AclEntryBase} for the entries.
 */
public interface AccessControlled {
    /**
     * Attribute name of the embedded {@link Ownership}.
     */
    String OWNERSHIP = "ownership";
    /**
     * Attribute name of the {@link Visibility}.
     */
    String VISIBILITY = "visibility";

    Ownership getOwnership();

    Visibility getVisibility();
}
