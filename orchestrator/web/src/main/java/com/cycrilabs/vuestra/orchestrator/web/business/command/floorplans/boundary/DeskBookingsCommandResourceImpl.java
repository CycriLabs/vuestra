package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsCommandResourceImpl implements DeskBookingsCommandResource {
    private final DeskBookingsCommandService service;

    @Override
    public void cancel(final UUID bookingId) {
        FloorPlanErrors.answer(() -> service.cancel(bookingId));
    }
}
