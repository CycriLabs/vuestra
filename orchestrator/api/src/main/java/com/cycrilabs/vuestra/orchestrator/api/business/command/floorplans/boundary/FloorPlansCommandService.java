package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.UploadFloorPlanImageProcessRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands on the floor plans of an organization; they require the role admin or owner.
 * Organizations the person is not employed by, and floor plans of other organizations, raise a
 * {@link DataNotFoundException}, missing roles an
 * {@link com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException}
 * before any process is started.
 */
public interface FloorPlansCommandService {
    ProcessResponseDTO<FloorPlanDTO> create(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<CreateFloorPlanDTO> request)
            throws DataNotFoundException;

    ProcessResponseDTO<FloorPlanDTO> update(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId,
            @NotNull @Valid final ProcessRequestDTO<UpdateFloorPlanDTO> request)
            throws DataNotFoundException;

    /**
     * Saves the layout and keeps the desks in sync with it.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException
     *         if the floor plan has been changed by someone else
     */
    ProcessResponseDTO<FloorPlanDTO> saveLayout(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId,
            @NotNull @Valid final ProcessRequestDTO<SaveFloorPlanLayoutDTO> request)
            throws DataNotFoundException;

    /**
     * Stores a background image of the floor plan (PNG, JPEG or WebP, at most 10 MB); the layout
     * references it by {@link FloorPlanImageDTO#ref()}.
     */
    ProcessResponseDTO<FloorPlanImageDTO> uploadImage(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId,
            @NotNull final UploadFloorPlanImageProcessRequestDTO request)
            throws DataNotFoundException;

    /**
     * Deletes the floor plan with its desks and their bookings.
     */
    void delete(@NotNull final UUID organizationId, @NotNull final UUID floorPlanId)
            throws DataNotFoundException;

    /**
     * Closes the floor plan from one day until another; existing bookings are kept.
     */
    ProcessResponseDTO<FloorPlanClosureDTO> createClosure(@NotNull final UUID organizationId,
            @NotNull final UUID floorPlanId,
            @NotNull final ProcessRequestDTO<CreateFloorPlanClosureDTO> request)
            throws DataNotFoundException;

    void deleteClosure(@NotNull final UUID organizationId, @NotNull final UUID floorPlanId,
            @NotNull final UUID closureId) throws DataNotFoundException;

    /**
     * Changes the desk booking settings of the organization; existing bookings are kept.
     */
    ProcessResponseDTO<DeskBookingSettingsDTO> updateSettings(@NotNull final UUID organizationId,
            @NotNull final ProcessRequestDTO<UpdateDeskBookingSettingsDTO> request)
            throws DataNotFoundException;
}
