package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

/**
 * The person a desk is booked by.
 */
public record BookingPersonDTO(UUID id, String firstName, String lastName) {
}
