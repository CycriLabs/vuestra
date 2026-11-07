package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingSeriesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingSeriesCommandResourceImpl implements DeskBookingSeriesCommandResource {
    private final DeskBookingsCommandService service;

    @Override
    public void cancel(final UUID seriesId) {
        FloorPlanErrors.answer(() -> service.cancelSeries(seriesId));
    }
}
