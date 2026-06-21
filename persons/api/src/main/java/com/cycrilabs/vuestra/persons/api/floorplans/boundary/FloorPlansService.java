package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface FloorPlansService {
    FloorPlanDTO createFloorPlan(CreateFloorPlanDTO floorPlan) throws DuplicateEntityKeyException;

    ListDTO<FloorPlanDTO> readFloorPlans(UUID organizationId);

    FloorPlanDTO readFloorPlan(UUID id) throws DataNotFoundException;

    FloorPlanDTO updateFloorPlan(UUID id, UpdateFloorPlanDTO floorPlan)
            throws DataNotFoundException;

    void deleteFloorPlan(UUID id) throws DataNotFoundException;

    DeskDTO createDesk(UUID floorPlanId, CreateDeskDTO desk) throws DataNotFoundException,
            DuplicateEntityKeyException;

    List<DeskDTO> readDesks(UUID floorPlanId);

    DeskDTO updateDesk(UUID floorPlanId, UUID deskId, UpdateDeskDTO desk)
            throws DataNotFoundException;

    void deleteDesk(UUID floorPlanId, UUID deskId) throws DataNotFoundException;

    List<DeskAvailabilityDTO> checkDeskAvailability(UUID floorPlanId, LocalDate date);

    DeskBookingDTO createBooking(CreateDeskBookingDTO booking) throws DataNotFoundException,
            DuplicateEntityKeyException;

    ListDTO<DeskBookingDTO> readBookings(UUID userId, UUID deskId, LocalDate startDate,
            LocalDate endDate);

    void deleteBooking(UUID id) throws DataNotFoundException;
}
