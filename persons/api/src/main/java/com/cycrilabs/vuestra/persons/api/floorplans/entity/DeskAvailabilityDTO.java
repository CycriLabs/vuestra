package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A desk of a floor plan with its bookings on a given date.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeskAvailabilityDTO {
    private UUID deskId;
    private String markerId;
    private String number;
    private boolean active;
    private List<DeskBookingDTO> bookings;
}
