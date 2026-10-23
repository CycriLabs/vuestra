package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Floor plans of organizations, their bookable desks and desk bookings. Desks are maintained
 * through the layout of a floor plan. Floor plans are visible to the members of their
 * organization and changed by its admins and owners; floor plans of archived organizations are
 * read-only.
 */
public interface FloorPlansService {
    /**
     * Creates a floor plan with an empty layout.
     */
    FloorPlanDTO createFloorPlan(CreateFloorPlanDTO floorPlan) throws DataNotFoundException;

    /**
     * Floor plans of the organization, without layout and desks.
     */
    ListDTO<FloorPlanDTO> readFloorPlans(UUID organizationId) throws DataNotFoundException;

    /**
     * The floor plan with layout and desks.
     */
    FloorPlanDTO readFloorPlan(UUID id) throws DataNotFoundException;

    FloorPlanDTO updateFloorPlan(UUID id, UpdateFloorPlanDTO floorPlan)
            throws DataNotFoundException;

    /**
     * Saves the layout and keeps the desks in sync with its desk markers: desks are created,
     * updated and deleted by marker ID.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         if the layout or its desks are invalid, or a deleted desk has upcoming bookings
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException
     *         if the version does not match the stored one
     */
    FloorPlanDTO saveLayout(UUID id, SaveFloorPlanLayoutDTO layout) throws DataNotFoundException;

    /**
     * Deletes the floor plan with its desks and their bookings.
     */
    void deleteFloorPlan(UUID id) throws DataNotFoundException;

    List<DeskDTO> readDesks(UUID floorPlanId) throws DataNotFoundException;

    /**
     * The desks of the floor plan with their bookings on the given date.
     */
    List<DeskAvailabilityDTO> checkDeskAvailability(UUID floorPlanId, LocalDate date)
            throws DataNotFoundException;

    DeskBookingDTO createBooking(CreateDeskBookingDTO booking) throws DataNotFoundException,
            DuplicateEntityKeyException;

    ListDTO<DeskBookingDTO> readBookings(UUID personId, UUID deskId, LocalDate startDate,
            LocalDate endDate);

    void deleteBooking(UUID id) throws DataNotFoundException;
}
