package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * Closes a floor plan from one day until another, both inclusive.
 */
@Getter
@Setter
public class CreateFloorPlanClosureDTO {
    @NotNull
    private LocalDate from;
    @NotNull
    private LocalDate until;
    @Size(max = 255)
    private String reason;
}
