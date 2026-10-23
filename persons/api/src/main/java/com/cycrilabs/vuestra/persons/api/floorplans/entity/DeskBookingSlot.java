package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * Part of the day a desk is booked for. {@link #FULL_DAY} overlaps {@link #MORNING} and
 * {@link #AFTERNOON}.
 */
public enum DeskBookingSlot {
    FULL_DAY,
    MORNING,
    AFTERNOON
}
