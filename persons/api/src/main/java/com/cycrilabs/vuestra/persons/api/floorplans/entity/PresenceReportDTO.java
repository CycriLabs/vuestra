package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.List;

/**
 * Who booked a desk on which days of a date range, ordered by name.
 */
public record PresenceReportDTO(LocalDate from, LocalDate to,
                                List<PresenceReportPersonDTO> persons) {
}
