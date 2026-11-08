package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.UUID;

/**
 * How busy a floor plan is on a day, and who is there.
 *
 * @param activeDesks
 *         the active desks of the floor plan
 * @param closed
 *         whether the floor plan is closed or does not book on the weekday
 * @param bookedMorning
 *         desks booked in the morning, full-day bookings included
 * @param bookedAfternoon
 *         desks booked in the afternoon, full-day bookings included
 * @param bookings
 *         the bookings with their persons; only the own bookings if booker names are hidden from
 *         the current person
 */
public record OfficePresenceFloorPlanDTO(UUID floorPlanId, String name, String building,
                                         int activeDesks, boolean closed, long bookedMorning,
                                         long bookedAfternoon,
                                         List<OfficePresenceBookingDTO> bookings) {
}
