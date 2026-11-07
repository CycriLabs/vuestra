package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * A date of a desk booking series and the booking rules it violates; occurrences without
 * violations can be booked.
 */
public record DeskBookingOccurrenceDTO(LocalDate date, List<APIErrorDetailDTO> violations) {
    public boolean isBookable() {
        return violations == null || violations.isEmpty();
    }
}
