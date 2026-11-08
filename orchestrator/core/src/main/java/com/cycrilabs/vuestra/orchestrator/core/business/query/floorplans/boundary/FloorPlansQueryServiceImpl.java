package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.boundary;

import java.io.OutputStream;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.FloorPlansQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.FloorPlanImagesController;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskPropertiesService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FreeDesksService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDesksRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlansQueryServiceImpl implements FloorPlansQueryService {
    private final FloorPlansService service;
    private final DeskPropertiesService deskPropertiesService;
    private final FreeDesksService freeDesksService;
    private final FloorPlanImagesController imagesController;

    @Override
    public ListDTO<FloorPlanDTO> read(final UUID organizationId) throws DataNotFoundException {
        return service.readFloorPlans(organizationId);
    }

    /**
     * The floor plan, if it belongs to the organization; floor plans of other organizations are
     * not found.
     */
    @Override
    public FloorPlanDTO read(final UUID organizationId, final UUID floorPlanId)
            throws DataNotFoundException {
        final FloorPlanDTO floorPlan = service.readFloorPlan(floorPlanId);
        if (!organizationId.equals(floorPlan.getOrganizationId())) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No floor plan with given ID \"{0}\" found", floorPlanId));
        }
        return floorPlan;
    }

    @Override
    public List<FloorPlanClosureDTO> readClosures(final UUID organizationId,
            final UUID floorPlanId) throws DataNotFoundException {
        read(organizationId, floorPlanId);
        return service.readClosures(floorPlanId);
    }

    @Override
    public DeskBookingSettingsDTO readSettings(final UUID organizationId)
            throws DataNotFoundException {
        return service.readDeskBookingSettings(organizationId);
    }

    @Override
    public FloorPlanAvailabilityDTO readAvailability(final UUID organizationId,
            final UUID floorPlanId, final LocalDate date, final UUID personId)
            throws DataNotFoundException {
        read(organizationId, floorPlanId);
        return service.readAvailability(floorPlanId, date, personId, DeskType.DESK);
    }

    @Override
    public List<PropertyDefinitionDTO> readDeskProperties(final UUID organizationId)
            throws DataNotFoundException {
        return deskPropertiesService.list(organizationId, PropertyEntityType.DESK);
    }

    @Override
    public List<FreeDeskDTO> searchFreeDesks(final UUID organizationId,
            final FreeDesksRequestDTO request) throws DataNotFoundException {
        return freeDesksService.search(organizationId, request);
    }

    @Override
    public FloorPlanImageDTO readImage(final UUID organizationId, final UUID floorPlanId,
            final UUID imageId) throws DataNotFoundException {
        read(organizationId, floorPlanId);
        return imagesController.read(floorPlanId, imageId);
    }

    @Override
    public void writeImage(final UUID imageId, final OutputStream outputStream)
            throws DataNotFoundException {
        imagesController.write(imageId, outputStream);
    }
}
