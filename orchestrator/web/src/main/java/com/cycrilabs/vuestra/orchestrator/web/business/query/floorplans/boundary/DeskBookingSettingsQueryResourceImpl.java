package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.FloorPlansQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingSettingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingSettingsQueryResourceImpl implements DeskBookingSettingsQueryResource {
    private final FloorPlansQueryService service;

    @Override
    public DeskBookingSettingsDTO read(final UUID organizationId) {
        return FloorPlanErrors.answer(() -> service.readSettings(organizationId));
    }
}
