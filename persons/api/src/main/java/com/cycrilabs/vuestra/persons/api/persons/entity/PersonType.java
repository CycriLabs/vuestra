package com.cycrilabs.vuestra.persons.api.persons.entity;

/**
 * Defines to possible types of a person.
 */
public enum PersonType {
    /**
     * Type for a natural person. This is typically used for physically existing persons.
     */
    NATURAL,

    /**
     * Type for a juristic person. This is typically used for organizations, i.e. physically
     * non-existing persons.
     */
    JURISTIC
}
