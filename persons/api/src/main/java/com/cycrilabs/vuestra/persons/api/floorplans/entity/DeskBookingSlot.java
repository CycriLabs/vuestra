package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * Part of the day a desk is booked for. {@link #FULL_DAY} overlaps {@link #MORNING} and
 * {@link #AFTERNOON}.
 */
public enum DeskBookingSlot {
    FULL_DAY,
    MORNING,
    AFTERNOON;

    /**
     * Whether a booking for this slot and one for the other slot on the same day overlap.
     */
    public boolean overlaps(final DeskBookingSlot other) {
        return this == other || this == FULL_DAY || other == FULL_DAY;
    }
}
