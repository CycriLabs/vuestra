package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;

/**
 * Booked desk slots per day of the week, summed over a date range.
 */
public record WeekdayBookingsDTO(DayOfWeek weekday, long bookedSlots, long bookableSlots) {
}
