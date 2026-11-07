package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * A booking before and after a change.
 */
public record DeskBookingChangeDTO(DeskBookingDTO before, DeskBookingDTO after) {
}
