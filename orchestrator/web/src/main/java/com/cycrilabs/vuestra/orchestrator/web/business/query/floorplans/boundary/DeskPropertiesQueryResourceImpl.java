package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.FloorPlansQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskPropertiesQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskPropertiesQueryResourceImpl implements DeskPropertiesQueryResource {
    private final FloorPlansQueryService service;

    @Override
    public List<PropertyDefinitionDTO> read(final UUID organizationId, final DeskType type) {
        return FloorPlanErrors.answer(() -> service.readDeskProperties(organizationId, type));
    }
}
