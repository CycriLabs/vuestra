package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.ColleaguesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OfficePresenceQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceDTO;

@RequiredArgsConstructor
@RequestScoped
public class OfficePresenceQueryResourceImpl implements OfficePresenceQueryResource {
    private final ColleaguesQueryService service;

    @Override
    public OfficePresenceDTO read(final UUID organizationId, final LocalDate date) {
        return FloorPlanErrors.answer(() -> service.readOfficePresence(organizationId, date));
    }
}
