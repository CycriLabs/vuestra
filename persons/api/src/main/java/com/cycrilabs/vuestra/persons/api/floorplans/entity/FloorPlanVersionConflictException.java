package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * Exception thrown when a floor plan is saved based on an outdated version, i.e. it has been
 * changed by someone else in the meantime.
 */
public class FloorPlanVersionConflictException extends RuntimeException {
    public FloorPlanVersionConflictException(final String message) {
        super(message);
    }
}
