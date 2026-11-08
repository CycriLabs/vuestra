package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.FloorPlansQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.FloorPlansQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.ContentDispositions;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlansQueryResourceImpl implements FloorPlansQueryResource {
    private final FloorPlansQueryService service;

    @Override
    public ListDTO<FloorPlanDTO> read(final UUID organizationId) {
        return FloorPlanErrors.answer(() -> service.read(organizationId));
    }

    @Override
    public FloorPlanDTO read(final UUID organizationId, final UUID floorPlanId) {
        return FloorPlanErrors.answer(() -> service.read(organizationId, floorPlanId));
    }

    @Override
    public FloorPlanAvailabilityDTO readAvailability(final UUID organizationId,
            final UUID floorPlanId, final LocalDate date, final UUID personId,
            final DeskType type) {
        return FloorPlanErrors.answer(() -> service.readAvailability(organizationId, floorPlanId,
                date, personId, type));
    }

    @Override
    public List<FloorPlanClosureDTO> readClosures(final UUID organizationId,
            final UUID floorPlanId) {
        return FloorPlanErrors.answer(() -> service.readClosures(organizationId, floorPlanId));
    }

    @Override
    public Response readImage(final UUID organizationId, final UUID floorPlanId,
            final UUID imageId) {
        final FloorPlanImageDTO image = FloorPlanErrors.answer(
                () -> service.readImage(organizationId, floorPlanId, imageId));
        final StreamingOutput streamingOutput = outputStream -> FloorPlanErrors.answer(
                () -> service.writeImage(imageId, outputStream));
        return Response.ok(streamingOutput, image.mimeType())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDispositions.inline(image.fileName()))
                .build();
    }
}
