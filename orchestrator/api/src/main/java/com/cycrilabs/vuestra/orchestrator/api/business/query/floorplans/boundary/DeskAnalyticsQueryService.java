package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface DeskAnalyticsQueryService {
    OccupancyDTO readOccupancy(@NotNull UUID organizationId, @NotNull LocalDate from,
            @NotNull LocalDate to, UUID floorPlanId, @NotNull DeskType type)
            throws DataNotFoundException;

    /**
     * The occupancy per day and floor plan as CSV.
     */
    String exportOccupancy(@NotNull UUID organizationId, @NotNull LocalDate from,
            @NotNull LocalDate to, UUID floorPlanId, @NotNull DeskType type)
            throws DataNotFoundException;

    PresenceReportDTO readPresenceReport(@NotNull UUID organizationId, @NotNull LocalDate from,
            @NotNull LocalDate to, UUID floorPlanId, @NotNull DeskType type)
            throws DataNotFoundException;

    /**
     * The presence report as CSV, one row per person and one column per day.
     */
    String exportPresenceReport(@NotNull UUID organizationId, @NotNull LocalDate from,
            @NotNull LocalDate to, UUID floorPlanId, @NotNull DeskType type)
            throws DataNotFoundException;
}
