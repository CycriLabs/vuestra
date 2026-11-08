package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.List;

/**
 * Who is in the office of an organization on a day, per floor plan.
 *
 * @param namesVisible
 *         whether the current person sees who booked a desk
 */
public record OfficePresenceDTO(LocalDate date, boolean namesVisible,
                                List<OfficePresenceFloorPlanDTO> floorPlans) {
}
