package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * A free desk close to a favourite colleague who is in the office.
 *
 * @param colleague
 *         the nearest favourite colleague on the same floor
 * @param colleagueDeskNumber
 *         the desk of that colleague
 * @param distance
 *         the distance between both desks in layout units
 */
public record DeskSuggestionDTO(FreeDeskDTO desk, BookingPersonDTO colleague,
                                String colleagueDeskNumber, double distance) {
}
