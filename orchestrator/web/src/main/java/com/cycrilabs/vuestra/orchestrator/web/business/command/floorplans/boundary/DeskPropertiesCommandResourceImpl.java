package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskPropertiesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskPropertiesCommandResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskPropertiesCommandResourceImpl implements DeskPropertiesCommandResource {
    private final DeskPropertiesCommandService service;

    @Override
    public ProcessResponseDTO<PropertyDefinitionDTO> create(final UUID organizationId,
            final ProcessRequestDTO<SavePropertyDefinitionDTO> request, final DeskType type) {
        return FloorPlanErrors.answer(() -> service.create(organizationId, request, type));
    }

    @Override
    public ProcessResponseDTO<PropertyDefinitionDTO> update(final UUID organizationId,
            final String key, final ProcessRequestDTO<SavePropertyDefinitionDTO> request,
            final DeskType type) {
        return FloorPlanErrors.answer(() -> service.update(organizationId, key, request, type));
    }

    @Override
    public void delete(final UUID organizationId, final String key, final DeskType type) {
        FloorPlanErrors.answer(() -> service.delete(organizationId, key, type));
    }

    @Override
    public ProcessResponseDTO<List<PropertyDefinitionDTO>> reorder(final UUID organizationId,
            final ProcessRequestDTO<PropertyDefinitionOrderDTO> request, final DeskType type) {
        return FloorPlanErrors.answer(() -> service.reorder(organizationId, request, type));
    }
}
