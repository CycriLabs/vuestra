package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Search for free desks of an organization.
 */
@Getter
@Setter
public class FreeDesksRequestDTO {
    @NotNull
    private LocalDate date;
    @NotNull
    private DeskBookingSlot slot;
    /**
     * What to search for: desks or parking spaces.
     */
    @NotNull
    private DeskType type = DeskType.DESK;
    /**
     * The person to search for, e.g. an employee an admin books for; the current person if
     * {@code null}. Other persons require the role admin or owner.
     */
    private UUID personId;
    /**
     * Filters on the properties of the type as query parameters {@code prop.<key>} with their
     * value, see {@code PropertyFilters} of properties-ext.
     */
    private Map<String, String> propertyFilters = Map.of();
}
