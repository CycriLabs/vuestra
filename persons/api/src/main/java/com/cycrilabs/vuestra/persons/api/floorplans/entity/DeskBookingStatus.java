package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * Whether a booking is still ahead or already over, relative to today.
 */
public enum DeskBookingStatus {
    /**
     * Bookings of today and later, ordered oldest first.
     */
    UPCOMING,
    /**
     * Bookings before today, ordered newest first.
     */
    COMPLETED
}
