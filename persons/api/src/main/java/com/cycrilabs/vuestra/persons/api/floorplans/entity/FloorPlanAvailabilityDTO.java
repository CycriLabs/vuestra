package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * The desks of a floor plan with their bookings on a date, and the booking rules that apply to
 * the current person.
 *
 * @param bookingWindowDays
 *         how many days ahead of today desks can be booked
 * @param bookableWeekdays
 *         weekdays on which desks of the plan can be booked
 * @param closures
 *         closures of the plan that overlap today and the booking window
 * @param capacity
 *         capacity of the plan on the date per slot
 * @param maxUpcomingBookings
 *         how many bookings from today on a person may have in the organization; 0 is unlimited
 * @param upcomingBookings
 *         how many bookings from today on the current person has in the organization
 * @param cancellationCutoffDays
 *         how many days before the booking date own bookings can be cancelled at the latest
 * @param opensAt
 *         when meeting rooms of the plan can be booked from
 * @param closesAt
 *         when meeting room bookings of the plan end at the latest
 * @param roomMaxDurationMinutes
 *         how long a meeting room can be booked at most
 */
public record FloorPlanAvailabilityDTO(LocalDate date, int bookingWindowDays,
                                       Set<DayOfWeek> bookableWeekdays,
                                       List<FloorPlanClosureDTO> closures,
                                       List<SlotCapacityDTO> capacity,
                                       int maxUpcomingBookings, long upcomingBookings,
                                       int cancellationCutoffDays, LocalTime opensAt,
                                       LocalTime closesAt, int roomMaxDurationMinutes,
                                       List<DeskAvailabilityDTO> desks) {
}
