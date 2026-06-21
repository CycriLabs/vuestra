package com.cycrilabs.vuestra.persons.web.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.boundary.FloorPlansResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlansResourceImpl implements FloorPlansResource {
    private final FloorPlansService floorPlansController;

    @Override
    public FloorPlanDTO createFloorPlan(final CreateFloorPlanDTO floorPlan) {
        try {
            return floorPlansController.createFloorPlan(floorPlan);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public ListDTO<FloorPlanDTO> readFloorPlans(final UUID organizationId) {
        return floorPlansController.readFloorPlans(organizationId);
    }

    @Override
    public FloorPlanDTO readFloorPlan(final UUID id) {
        try {
            return floorPlansController.readFloorPlan(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public FloorPlanDTO updateFloorPlan(final UUID id, final UpdateFloorPlanDTO floorPlan) {
        try {
            return floorPlansController.updateFloorPlan(id, floorPlan);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public void deleteFloorPlan(final UUID id) {
        try {
            floorPlansController.deleteFloorPlan(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public DeskDTO createDesk(final UUID floorPlanId, final CreateDeskDTO desk) {
        try {
            return floorPlansController.createDesk(floorPlanId, desk);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public List<DeskDTO> readDesks(final UUID floorPlanId) {
        return floorPlansController.readDesks(floorPlanId);
    }

    @Override
    public DeskDTO updateDesk(final UUID floorPlanId, final UUID deskId, final UpdateDeskDTO desk) {
        try {
            return floorPlansController.updateDesk(floorPlanId, deskId, desk);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public void deleteDesk(final UUID floorPlanId, final UUID deskId) {
        try {
            floorPlansController.deleteDesk(floorPlanId, deskId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public List<DeskAvailabilityDTO> checkDeskAvailability(final UUID floorPlanId,
            final LocalDate date) {
        return floorPlansController.checkDeskAvailability(floorPlanId, date);
    }

    @Override
    public DeskBookingDTO createBooking(final CreateDeskBookingDTO booking) {
        try {
            return floorPlansController.createBooking(booking);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public ListDTO<DeskBookingDTO> readBookings(final UUID userId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        return floorPlansController.readBookings(userId, deskId, startDate, endDate);
    }

    @Override
    public void deleteBooking(final UUID id) {
        try {
            floorPlansController.deleteBooking(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
