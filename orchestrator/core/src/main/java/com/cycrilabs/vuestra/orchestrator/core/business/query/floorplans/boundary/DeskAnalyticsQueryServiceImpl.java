package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskAnalyticsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.DeskAnalyticsCsv;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingAnalyticsService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DeskAnalyticsQueryServiceImpl implements DeskAnalyticsQueryService {
    private final DeskBookingAnalyticsService analyticsService;

    @Override
    public OccupancyDTO readOccupancy(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId, final DeskType type)
            throws DataNotFoundException {
        return analyticsService.readOccupancy(organizationId, from, to, floorPlanId,
                type);
    }

    @Override
    public String exportOccupancy(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId, final DeskType type)
            throws DataNotFoundException {
        return DeskAnalyticsCsv.occupancy(readOccupancy(organizationId, from, to, floorPlanId,
                type));
    }

    @Override
    public PresenceReportDTO readPresenceReport(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId, final DeskType type)
            throws DataNotFoundException {
        return analyticsService.readPresenceReport(organizationId, from, to, floorPlanId,
                type);
    }

    @Override
    public String exportPresenceReport(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId, final DeskType type)
            throws DataNotFoundException {
        return DeskAnalyticsCsv.presenceReport(readPresenceReport(organizationId, from, to,
                floorPlanId, type));
    }
}
