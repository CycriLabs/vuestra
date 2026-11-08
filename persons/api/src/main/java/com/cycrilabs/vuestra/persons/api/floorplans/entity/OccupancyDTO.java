package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.List;

/**
 * Occupancy of the floor plans of an organization over a date range.
 *
 * @param bookingsToday
 *         bookings of today, independent of the range
 * @param bookingsThisWeek
 *         bookings from Monday to Sunday of the current week, independent of the range
 * @param days
 *         per day and floor plan, ordered by date and floor plan name
 * @param weekdays
 *         per day of the week, Monday first
 */
public record OccupancyDTO(LocalDate from, LocalDate to, long bookingsToday,
                           long bookingsThisWeek, List<OccupancyDayDTO> days,
                           List<WeekdayBookingsDTO> weekdays) {
}
