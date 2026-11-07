package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * The new desk, date and slot of a booking; the person stays the same.
 */
@Getter
@Setter
public class UpdateDeskBookingDTO {
    @NotNull
    private UUID deskId;
    @NotNull
    private LocalDate date;
    @NotNull
    private DeskBookingSlot slot;
}
