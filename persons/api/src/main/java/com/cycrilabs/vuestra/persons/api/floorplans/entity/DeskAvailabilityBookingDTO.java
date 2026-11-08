package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalTime;
import java.util.UUID;

/**
 * A booking of a desk within the availability of a floor plan.
 *
 * @param startTime
 *         start of a meeting room booking; {@code null} for other types
 * @param endTime
 *         end of a meeting room booking
 * @param mine
 *         whether the desk is booked by the current person
 * @param attending
 *         whether the current person attends the meeting room booking
 * @param person
 *         who booked the desk; {@code null} for bookings of others when the organization hides
 *         booker names from employees
 * @param title
 *         title of a meeting room booking; only for the person it is booked for, its attendees
 *         and admins
 */
public record DeskAvailabilityBookingDTO(UUID id, DeskBookingSlot slot, LocalTime startTime,
                                         LocalTime endTime, boolean mine, boolean attending,
                                         BookingPersonDTO person, String title) {
}
