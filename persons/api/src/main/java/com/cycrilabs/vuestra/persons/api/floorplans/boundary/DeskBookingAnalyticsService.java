package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * How the floor plans of an organization are used; for admins and owners.
 */
public interface DeskBookingAnalyticsService {
    /**
     * The longest date range of the occupancy, in days.
     */
    int MAX_OCCUPANCY_DAYS = 366;
    /**
     * The longest date range of the presence report, in days.
     */
    int MAX_PRESENCE_DAYS = 93;

    /**
     * Occupancy of the desks of a type of the floor plans, or of one floor plan, over the date
     * range (inclusive).
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         with {@code ANALYTICS_RANGE_INVALID} if the range ends before it starts or is
     *         longer than {@value #MAX_OCCUPANCY_DAYS} days
     */
    OccupancyDTO readOccupancy(UUID organizationId, LocalDate from, LocalDate to,
            UUID floorPlanId, DeskType type) throws DataNotFoundException;

    /**
     * The persons with bookings of desks of a type in the date range (inclusive), with their
     * bookings.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         with {@code PRESENCE_REPORT_DISABLED} if the organization turned the report off,
     *         or {@code ANALYTICS_RANGE_INVALID} if the range is invalid or longer than
     *         {@value #MAX_PRESENCE_DAYS} days
     */
    PresenceReportDTO readPresenceReport(UUID organizationId, LocalDate from, LocalDate to,
            UUID floorPlanId, DeskType type) throws DataNotFoundException;
}
