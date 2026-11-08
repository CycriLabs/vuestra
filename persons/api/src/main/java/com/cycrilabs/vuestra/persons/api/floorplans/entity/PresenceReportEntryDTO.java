package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A booking of a person within the presence report; meeting room bookings have a time range.
 */
public record PresenceReportEntryDTO(LocalDate date, DeskBookingSlot slot, LocalTime startTime,
                                     LocalTime endTime, String floorPlanName,
                                     String deskNumber) {
}
