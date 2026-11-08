package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskAnalyticsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskAnalyticsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskAnalyticsQueryResourceImpl implements DeskAnalyticsQueryResource {
    private static final String CSV_MEDIA_TYPE = "text/csv; charset=UTF-8";

    private final DeskAnalyticsQueryService service;

    @Override
    public OccupancyDTO readOccupancy(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId) {
        return FloorPlanErrors.answer(() -> service.readOccupancy(organizationId, from, to,
                floorPlanId));
    }

    @Override
    public Response exportOccupancy(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId) {
        return csv(FloorPlanErrors.answer(() -> service.exportOccupancy(organizationId, from, to,
                floorPlanId)), "desk-occupancy-" + from + "-" + to + ".csv");
    }

    @Override
    public PresenceReportDTO readPresenceReport(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId) {
        return FloorPlanErrors.answer(() -> service.readPresenceReport(organizationId, from, to,
                floorPlanId));
    }

    @Override
    public Response exportPresenceReport(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId) {
        return csv(FloorPlanErrors.answer(() -> service.exportPresenceReport(organizationId, from,
                to, floorPlanId)), "desk-presence-" + from + "-" + to + ".csv");
    }

    private static Response csv(final String content, final String fileName) {
        return Response.ok(content, CSV_MEDIA_TYPE)
                .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                .build();
    }
}
