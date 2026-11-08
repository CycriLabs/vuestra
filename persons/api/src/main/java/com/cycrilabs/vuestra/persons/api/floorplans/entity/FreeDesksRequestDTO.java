package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.Min;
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
    /**
     * Required for desks and parking spaces.
     */
    private DeskBookingSlot slot;
    /**
     * Time range of meeting rooms to search for; required for meeting rooms.
     */
    private LocalTime startTime;
    private LocalTime endTime;
    /**
     * Seats meeting rooms need at least.
     */
    @Min(1)
    private Integer minCapacity;
    /**
     * What to search for: desks, parking spaces or meeting rooms.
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
