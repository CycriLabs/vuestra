package com.cycrilabs.vuestra.acl.ext.entity;

/**
 * Who may read an access controlled entity besides its owner and the principals of its entries.
 */
public enum Visibility {
    /**
     * Only the owner and the principals of its entries.
     */
    PRIVATE,
    /**
     * Every authenticated user may read it.
     */
    AUTHENTICATED
}
