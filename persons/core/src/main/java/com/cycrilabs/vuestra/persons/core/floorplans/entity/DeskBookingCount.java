package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;

/**
 * How many bookings of a slot a floor plan had on a day.
 */
public record DeskBookingCount(LocalDate date, UUID floorPlanId, DeskBookingSlot slot,
                               long bookings) {
}
