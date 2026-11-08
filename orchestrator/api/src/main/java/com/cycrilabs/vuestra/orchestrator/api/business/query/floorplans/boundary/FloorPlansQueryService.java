package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.io.OutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDesksRequestDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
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
     * The closures of the floor plan, ordered by their start.
     */
    List<FloorPlanClosureDTO> readClosures(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId) throws DataNotFoundException;

    /**
     * The desk booking settings of the organization.
     */
    DeskBookingSettingsDTO readSettings(@NotNull final UUID organizationId)
            throws DataNotFoundException;

    /**
     * The desks of a type of the floor plan with their bookings on the date, and the booking
     * rules that apply to the person, the current person if {@code null}; other persons require
     * the role admin or owner.
     */
    FloorPlanAvailabilityDTO readAvailability(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId, @NotNull final LocalDate date, final UUID personId,
            @NotNull final DeskType type) throws DataNotFoundException;

    /**
     * The properties of the desks of a type of the organization, ordered by their position.
     */
    List<PropertyDefinitionDTO> readDeskProperties(@NotNull final UUID organizationId,
            @NotNull final DeskType type) throws DataNotFoundException;

    /**
     * The desks of all floor plans of the organization that are free for the slot on the date
     * and match the property filters.
     */
    List<FreeDeskDTO> searchFreeDesks(@NotNull final UUID organizationId,
            @NotNull @Valid final FreeDesksRequestDTO request) throws DataNotFoundException;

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
