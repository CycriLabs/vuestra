package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

/**
 * How many desk slots of a floor plan were booked on a day, against how many could be booked. A
 * half day is one slot, a full day two.
 *
 * @param bookableSlots
 *         two per active desk on bookable weekdays outside closures, otherwise 0
 */
public record OccupancyDayDTO(LocalDate date, UUID floorPlanId, String floorPlanName,
                              long bookedSlots, long bookableSlots) {
}
