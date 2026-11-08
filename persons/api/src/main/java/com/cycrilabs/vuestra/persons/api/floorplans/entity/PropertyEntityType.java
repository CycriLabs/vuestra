package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.EnumSet;
import java.util.Set;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;

/**
 * Entities of an organization that have user-defined properties, with the property types they
 * support.
 */
public enum PropertyEntityType {
    /**
     * Desks of floor plans; their types are those the free desk search can filter by.
     */
    DESK(EnumSet.of(PropertyType.CHECKBOX, PropertyType.NUMBER, PropertyType.TEXT,
            PropertyType.SELECT, PropertyType.MULTI_SELECT)),
    /**
     * Parking spaces of floor plans, e.g. with EV charging.
     */
    PARKING_SPACE(EnumSet.of(PropertyType.CHECKBOX, PropertyType.NUMBER, PropertyType.TEXT,
            PropertyType.SELECT, PropertyType.MULTI_SELECT)),
    /**
     * Meeting rooms of floor plans, e.g. with video conferencing.
     */
    MEETING_ROOM(EnumSet.of(PropertyType.CHECKBOX, PropertyType.NUMBER, PropertyType.TEXT,
            PropertyType.SELECT, PropertyType.MULTI_SELECT));

    private final Set<PropertyType> supportedTypes;

    PropertyEntityType(final Set<PropertyType> supportedTypes) {
        this.supportedTypes = supportedTypes;
    }

    public Set<PropertyType> supportedTypes() {
        return supportedTypes;
    }
}
