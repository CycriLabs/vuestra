package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.mappers.PayloadTooLargeException;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.FloorPlansCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.FloorPlansCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.entity.UploadFloorPlanImageProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.UploadedFiles;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlansCommandResourceImpl implements FloorPlansCommandResource {
    private final FloorPlansCommandService service;

    @Override
    public ProcessResponseDTO<FloorPlanDTO> create(final UUID organizationId,
            final ProcessRequestDTO<CreateFloorPlanDTO> request) {
        return FloorPlanErrors.answer(() -> service.create(organizationId, request));
    }

    @Override
    public ProcessResponseDTO<FloorPlanDTO> update(final UUID organizationId,
            final UUID floorPlanId, final ProcessRequestDTO<UpdateFloorPlanDTO> request) {
        return FloorPlanErrors.answer(() -> service.update(organizationId, floorPlanId, request));
    }

    @Override
    public ProcessResponseDTO<FloorPlanDTO> saveLayout(final UUID organizationId,
            final UUID floorPlanId, final ProcessRequestDTO<SaveFloorPlanLayoutDTO> request) {
        return FloorPlanErrors.answer(
                () -> service.saveLayout(organizationId, floorPlanId, request));
    }

    @Override
    public ProcessResponseDTO<FloorPlanImageDTO> uploadImage(final UUID organizationId,
            final UUID floorPlanId, final UploadFloorPlanImageProcessRequestDTO payload) {
        // answered here, as generic client errors of the service would end as HTTP 500
        if (payload.getFile() != null && payload.getFile().size() > FloorPlanImageDTO.MAX_SIZE) {
            throw new PayloadTooLargeException("The image exceeds the maximum size of 10 MB");
        }
        final var request =
                new com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.UploadFloorPlanImageProcessRequestDTO();
        request.setFile(UploadedFiles.of(payload.getFile()));
        request.setPayload(payload.getPayload());
        return FloorPlanErrors.answer(
                () -> service.uploadImage(organizationId, floorPlanId, request));
    }

    @Override
    public void delete(final UUID organizationId, final UUID floorPlanId) {
        FloorPlanErrors.answer(() -> service.delete(organizationId, floorPlanId));
    }

    @Override
    public ProcessResponseDTO<FloorPlanClosureDTO> createClosure(final UUID organizationId,
            final UUID floorPlanId, final ProcessRequestDTO<CreateFloorPlanClosureDTO> request) {
        return FloorPlanErrors.answer(
                () -> service.createClosure(organizationId, floorPlanId, request));
    }

    @Override
    public void deleteClosure(final UUID organizationId, final UUID floorPlanId,
            final UUID closureId) {
        FloorPlanErrors.answer(() -> service.deleteClosure(organizationId, floorPlanId,
                closureId));
    }
}
