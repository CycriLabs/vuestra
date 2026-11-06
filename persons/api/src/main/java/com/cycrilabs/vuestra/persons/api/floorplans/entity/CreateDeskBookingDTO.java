package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Booking of a desk for the current person.
 */
@Getter
@Setter
public class CreateDeskBookingDTO {
    @NotNull
    private UUID deskId;
    @NotNull
    private LocalDate date;
    @NotNull
    private DeskBookingSlot slot;
    /**
     * The employee to book the desk for; {@code null} books it for the current person. Only
     * admins and owners of the organization may book for others.
     */
    private UUID personId;
}
