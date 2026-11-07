package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingSeriesQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingSeriesQueryResourceImpl implements DeskBookingSeriesQueryResource {
    private final DeskBookingsQueryService service;

    @Override
    public DeskBookingSeriesDTO read(final UUID seriesId) {
        return FloorPlanErrors.answer(() -> service.readSeries(seriesId));
    }

    @Override
    public Response readCalendar(final UUID seriesId) {
        return CalendarResponses.attachment(
                FloorPlanErrors.answer(() -> service.readSeriesCalendar(seriesId)),
                "desk-booking-series.ics");
    }
}
