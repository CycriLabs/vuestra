package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.FloorPlansCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingSettingsCommandResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingSettingsCommandResourceImpl implements DeskBookingSettingsCommandResource {
    private final FloorPlansCommandService service;

    @Override
    public ProcessResponseDTO<DeskBookingSettingsDTO> update(final UUID organizationId,
            final ProcessRequestDTO<UpdateDeskBookingSettingsDTO> request) {
        return FloorPlanErrors.answer(() -> service.updateSettings(organizationId, request));
    }
}
