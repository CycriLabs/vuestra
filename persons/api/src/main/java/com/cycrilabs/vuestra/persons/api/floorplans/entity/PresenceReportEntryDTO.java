package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;

/**
 * A booking of a person within the presence report.
 */
public record PresenceReportEntryDTO(LocalDate date, DeskBookingSlot slot, String floorPlanName,
                                     String deskNumber) {
}
