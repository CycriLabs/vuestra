package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

/**
 * A booking of a desk within the availability of a floor plan.
 *
 * @param mine
 *         whether the desk is booked by the current person
 * @param person
 *         who booked the desk; {@code null} for bookings of others when the organization hides
 *         booker names from employees
 */
public record DeskAvailabilityBookingDTO(UUID id, DeskBookingSlot slot, boolean mine,
                                         BookingPersonDTO person) {
}
