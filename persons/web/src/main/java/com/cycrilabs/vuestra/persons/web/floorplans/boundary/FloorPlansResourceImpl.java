package com.cycrilabs.vuestra.persons.web.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.boundary.FloorPlansResource;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlansResourceImpl implements FloorPlansResource {
    private final FloorPlansService floorPlansController;

    @Override
    public FloorPlanDTO createFloorPlan(final CreateFloorPlanDTO floorPlan) {
        try {
            return floorPlansController.createFloorPlan(floorPlan);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<FloorPlanDTO> readFloorPlans(final UUID organizationId) {
        try {
            return floorPlansController.readFloorPlans(organizationId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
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
    public FloorPlanDTO saveLayout(final UUID id, final SaveFloorPlanLayoutDTO layout) {
        try {
            return floorPlansController.saveLayout(id, layout);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidFloorPlanException e) {
            throw new BadRequestException(e);
        } catch (final FloorPlanVersionConflictException e) {
            throw new ClientErrorException(e.getMessage(), Response.Status.CONFLICT, e);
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
    public List<DeskDTO> readDesks(final UUID floorPlanId) {
        try {
            return floorPlansController.readDesks(floorPlanId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public List<FloorPlanClosureDTO> readClosures(final UUID floorPlanId) {
        try {
            return floorPlansController.readClosures(floorPlanId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public FloorPlanClosureDTO createClosure(final UUID floorPlanId,
            final CreateFloorPlanClosureDTO closure) {
        try {
            return floorPlansController.createClosure(floorPlanId, closure);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidFloorPlanException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public void deleteClosure(final UUID floorPlanId, final UUID closureId) {
        try {
            floorPlansController.deleteClosure(floorPlanId, closureId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public DeskBookingSettingsDTO readDeskBookingSettings(final UUID organizationId) {
        try {
            return floorPlansController.readDeskBookingSettings(organizationId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public DeskBookingSettingsDTO updateDeskBookingSettings(final UUID organizationId,
            final UpdateDeskBookingSettingsDTO settings) {
        try {
            return floorPlansController.updateDeskBookingSettings(organizationId, settings);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public FloorPlanAvailabilityDTO readAvailability(final UUID floorPlanId,
            final LocalDate date, final UUID personId, final DeskType type) {
        try {
            return floorPlansController.readAvailability(floorPlanId, date, personId,
                    type == null ? DeskType.DESK : type);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public DeskBookingDTO createBooking(final UUID organizationId,
            final CreateDeskBookingDTO booking) {
        try {
            return floorPlansController.createBooking(organizationId, booking);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidFloorPlanException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public DeskBookingDTO readBooking(final UUID id) {
        try {
            return floorPlansController.readBooking(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<DeskBookingDTO> readOrganizationBookings(final UUID organizationId,
            final DeskBookingsRequestParamDTO requestParams) {
        try {
            return floorPlansController.readOrganizationBookings(organizationId,
                    DeskBookingsRequestParamMapper.toDeskBookingsRequest(requestParams));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<DeskBookingDTO> readMyBookings(
            final DeskBookingsRequestParamDTO requestParams) {
        return floorPlansController.readMyBookings(
                DeskBookingsRequestParamMapper.toDeskBookingsRequest(requestParams));
    }

    @Override
    public void deleteBooking(final UUID id) {
        try {
            floorPlansController.deleteBooking(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidFloorPlanException e) {
            throw new BadRequestException(e);
        }
    }
}
