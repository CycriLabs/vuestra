package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.time.LocalDate;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface DeskBookingsQueryService {
    /**
     * Bookings of the current person on or after the date (today if not given), across
     * organizations, ordered by date and slot.
     */
    ListDTO<DeskBookingDTO> readMine(final LocalDate from);
}
