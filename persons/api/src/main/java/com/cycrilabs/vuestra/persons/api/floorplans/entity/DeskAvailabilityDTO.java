package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A desk of a floor plan with its bookings on a given date.
 *
 * @param properties
 *         values of the desk properties by key
 */
public record DeskAvailabilityDTO(UUID deskId, String markerId, String number, boolean active,
                                  Map<String, Object> properties,
                                  List<DeskAvailabilityBookingDTO> bookings) {
}
