package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;

/**
 * The bookings of a person within the presence report, ordered by date and slot.
 */
public record PresenceReportPersonDTO(BookingPersonDTO person,
                                      List<PresenceReportEntryDTO> entries) {
}
