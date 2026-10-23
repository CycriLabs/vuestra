package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.List;

/**
 * The desks of a floor plan with their bookings on a date.
 *
 * @param bookingWindowDays
 *         how many days ahead of today desks can be booked
 */
public record FloorPlanAvailabilityDTO(LocalDate date, int bookingWindowDays,
                                       List<DeskAvailabilityDTO> desks) {
}
