package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * How many desks of a floor plan can be booked for a slot of a day, how many are booked and how
 * many are left. A full day is limited by the more booked half of the day.
 */
public record SlotCapacityDTO(DeskBookingSlot slot, int capacity, int booked, int free) {
}
