package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * How often a desk booking series repeats.
 */
public enum DeskBookingFrequency {
    /**
     * Every N days from the start date.
     */
    DAILY,
    /**
     * On selected weekdays of every N-th week, counted from the week of the start date.
     */
    WEEKLY
}
