package com.cycrilabs.vuestra.acl.ext.entity;

/**
 * Type of a principal that owns an entity or is granted access to it.
 */
public enum PrincipalType {
    PERSON,
    /**
     * An organization, i.e. all persons actively employed by it.
     */
    ORGANIZATION
}
