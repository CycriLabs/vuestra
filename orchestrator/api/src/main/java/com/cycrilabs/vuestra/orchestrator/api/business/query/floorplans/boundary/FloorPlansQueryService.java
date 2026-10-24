package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.io.OutputStream;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Floor plans of an organization of the current person.
 */
public interface FloorPlansQueryService {
    /**
     * The floor plans without layout and desks.
     */
    ListDTO<FloorPlanDTO> read(@NotNull final UUID organizationId) throws DataNotFoundException;

    /**
     * The floor plan with layout and desks.
     */
    FloorPlanDTO read(@NotNull final UUID organizationId, @NotNull final UUID floorPlanId)
            throws DataNotFoundException;

    /**
     * The desks of the floor plan with their bookings on the date.
     */
    FloorPlanAvailabilityDTO readAvailability(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId, @NotNull final LocalDate date)
            throws DataNotFoundException;

    /**
     * A background image of the floor plan; images of other floor plans are not found.
     */
    FloorPlanImageDTO readImage(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId, @NotNull final UUID imageId)
            throws DataNotFoundException;

    /**
     * Writes the content of a background image, read by {@link #readImage} before.
     */
    void writeImage(@NotNull final UUID imageId, @NotNull final OutputStream outputStream)
            throws DataNotFoundException;
}
