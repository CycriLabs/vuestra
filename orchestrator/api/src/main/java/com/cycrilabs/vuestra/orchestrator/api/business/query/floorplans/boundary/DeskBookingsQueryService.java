package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface DeskBookingsQueryService {
    /**
     * Bookings of the current person across organizations, filtered and paged by the request.
     * Upcoming bookings and bookings without status are ordered by date and slot, completed ones
     * newest first.
     */
    ListDTO<DeskBookingDTO> readMine(final DeskBookingsRequestDTO request);

    /**
     * Bookings of desks of the organization, filtered and paged by the request like
     * {@link #readMine(DeskBookingsRequestDTO)}; for admins and owners only.
     */
    ListDTO<DeskBookingDTO> readOrganization(final UUID organizationId,
            final DeskBookingsRequestDTO request) throws DataNotFoundException;

    /**
     * All bookings of desks of the organization matching the filters of the request, ignoring
     * its paging, as CSV; for admins and owners only.
     */
    String exportOrganization(final UUID organizationId, final DeskBookingsRequestDTO request)
            throws DataNotFoundException;
}
