package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.UUID;

/**
 * A desk of a floor plan with its bookings on a given date.
 */
public record DeskAvailabilityDTO(UUID deskId, String markerId, String number, boolean active,
                                  List<DeskAvailabilityBookingDTO> bookings) {
}
