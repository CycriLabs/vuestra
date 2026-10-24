package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

/**
 * A booking of a desk within the availability of a floor plan.
 *
 * @param mine
 *         whether the desk is booked by the current person
 */
public record DeskAvailabilityBookingDTO(UUID id, DeskBookingSlot slot, boolean mine,
                                         BookingPersonDTO person) {
}
