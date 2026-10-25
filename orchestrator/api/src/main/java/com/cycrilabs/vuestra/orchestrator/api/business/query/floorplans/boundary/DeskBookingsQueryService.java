package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface DeskBookingsQueryService {
    /**
     * Bookings of the current person across organizations, filtered and paged by the request.
     * Upcoming bookings and bookings without status are ordered by date and slot, completed ones
     * newest first.
     */
    ListDTO<DeskBookingDTO> readMine(final DeskBookingsRequestDTO request);
}
