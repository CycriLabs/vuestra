package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDesksRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Free desks across the floor plans of an organization of the current person.
 */
public interface FreeDesksService {
    /**
     * The active desks the person may book on the date and slot, ordered by floor plan, floor
     * and desk number. Left out are desks booked in an overlapping slot, desks restricted to
     * other teams, and floor plans that are closed, not bookable on the weekday or at their
     * capacity. Dates in the past and, for the own search, beyond the booking window are
     * rejected like bookings.
     */
    List<FreeDeskDTO> search(UUID organizationId, FreeDesksRequestDTO request)
            throws DataNotFoundException;
}
