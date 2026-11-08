package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

/**
 * A booking within the office presence of a day.
 *
 * @param favourite
 *         whether the person is a favourite colleague of the current person
 * @param mine
 *         whether the booking is the current person's own
 */
public record OfficePresenceBookingDTO(UUID bookingId, UUID deskId, String deskNumber,
                                       String floorId, String floorName, DeskBookingSlot slot,
                                       BookingPersonDTO person, boolean favourite, boolean mine) {
}
