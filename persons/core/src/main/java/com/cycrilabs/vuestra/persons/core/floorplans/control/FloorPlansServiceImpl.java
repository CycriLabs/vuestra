package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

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
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DesksRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
@Transactional
public class FloorPlansServiceImpl implements FloorPlansService {
    private final FloorPlanMapper floorPlanMapper;
    private final DeskMapper deskMapper;
    private final DeskBookingMapper deskBookingMapper;
    private final FloorPlansRepository floorPlansRepository;
    private final DesksRepository desksRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final PersonsRepository personsRepository;

    // Floor Plan Management
    @Override
    public FloorPlanDTO createFloorPlan(final CreateFloorPlanDTO dto)
            throws DuplicateEntityKeyException {
        final FloorPlan entity = floorPlanMapper.fromDTO(dto);
        floorPlansRepository.persist(entity);
        return floorPlanMapper.toDTO(entity);
    }

    @Override
    public ListDTO<FloorPlanDTO> readFloorPlans(final UUID organizationId) {
        final List<FloorPlanDTO> data = floorPlansRepository.findByOrganizationId(organizationId)
                .stream()
                .map(floorPlanMapper::toDTO)
                .toList();
        final Long dataCount = floorPlansRepository.countByOrganizationId(organizationId);
        return new ListDTO<>(data, dataCount);
    }

    @Override
    public FloorPlanDTO readFloorPlan(final UUID id) throws DataNotFoundException {
        final FloorPlan floorPlan = floorPlansRepository.readById(id);
        return floorPlanMapper.toDTO(floorPlan);
    }

    @Override
    public FloorPlanDTO updateFloorPlan(final UUID id, final UpdateFloorPlanDTO dto)
            throws DataNotFoundException {
        final FloorPlan entity = floorPlansRepository.readById(id);

        if (dto.getOfficeName() != null) {
            entity.setOfficeName(dto.getOfficeName());
        }
        if (dto.getBuildingReference() != null) {
            entity.setBuildingReference(dto.getBuildingReference());
        }
        if (dto.getBackgroundImageUrl() != null) {
            entity.setBackgroundImageUrl(dto.getBackgroundImageUrl());
        }

        floorPlansRepository.update(entity);
        return floorPlanMapper.toDTO(entity);
    }

    @Override
    public void deleteFloorPlan(final UUID id) throws DataNotFoundException {
        floorPlansRepository.delete(id);
    }

    // Desk Management
    @Override
    public DeskDTO createDesk(final UUID floorPlanId, final CreateDeskDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final FloorPlan floorPlan = floorPlansRepository.readById(floorPlanId);
        final Desk entity = deskMapper.fromDTO(dto);
        entity.setFloorPlan(floorPlan);
        desksRepository.persist(entity);
        return deskMapper.toDTO(entity);
    }

    @Override
    public List<DeskDTO> readDesks(final UUID floorPlanId) {
        return desksRepository.findByFloorPlanId(floorPlanId)
                .stream()
                .map(deskMapper::toDTO)
                .toList();
    }

    @Override
    public DeskDTO updateDesk(final UUID floorPlanId, final UUID deskId, final UpdateDeskDTO dto)
            throws DataNotFoundException {
        final Desk entity = desksRepository.readById(deskId);

        // Verify desk belongs to the floor plan
        if (!entity.getFloorPlan().getId().equals(floorPlanId)) {
            throw new DataNotFoundException("Desk does not belong to the specified floor plan");
        }

        if (dto.getDeskNumber() != null) {
            entity.setDeskNumber(dto.getDeskNumber());
        }
        if (dto.getPositionX() != null) {
            entity.setPositionX(dto.getPositionX());
        }
        if (dto.getPositionY() != null) {
            entity.setPositionY(dto.getPositionY());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }

        desksRepository.update(entity);
        return deskMapper.toDTO(entity);
    }

    @Override
    public void deleteDesk(final UUID floorPlanId, final UUID deskId) throws DataNotFoundException {
        final Desk entity = desksRepository.readById(deskId);

        // Verify desk belongs to the floor plan
        if (!entity.getFloorPlan().getId().equals(floorPlanId)) {
            throw new DataNotFoundException("Desk does not belong to the specified floor plan");
        }

        desksRepository.delete(deskId);
    }

    // Desk Availability
    @Override
    public List<DeskAvailabilityDTO> checkDeskAvailability(final UUID floorPlanId,
            final LocalDate date) {
        final List<Desk> desks = desksRepository.findByFloorPlanId(floorPlanId);
        final List<DeskBooking> bookings =
                deskBookingsRepository.findByFloorPlanAndDate(floorPlanId, date);

        // Create a map for quick booking lookup
        final Map<UUID, DeskBooking> bookingMap = bookings.stream()
                .collect(Collectors.toMap(b -> b.getDesk().getId(), b -> b));

        return desks.stream().map(desk -> {
            final DeskBooking booking = bookingMap.get(desk.getId());
            if (booking == null) {
                return new DeskAvailabilityDTO(desk.getId(), desk.getDeskNumber(), date, true,
                        null);
            } else {
                return new DeskAvailabilityDTO(desk.getId(), desk.getDeskNumber(), date, false,
                        booking.getUserId());
            }
        }).toList();
    }

    // Desk Booking Management
    @Override
    public DeskBookingDTO createBooking(final CreateDeskBookingDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Desk desk = desksRepository.readById(dto.getDeskId());

        // Check if desk is already booked for the date
        if (deskBookingsRepository.existsByDeskAndDate(dto.getDeskId(), dto.getBookingDate())) {
            throw new DuplicateEntityKeyException("Desk is already booked for the specified date");
        }

        final DeskBooking entity = deskBookingMapper.fromDTO(dto);
        entity.setDesk(desk);
        entity.setUserId(dto.getUserId());
        entity.setBookingDate(dto.getBookingDate());

        deskBookingsRepository.persist(entity);

        final DeskBookingDTO result = deskBookingMapper.toDTO(entity);

        // Populate user information
        try {
            final Person person = personsRepository.readById(dto.getUserId());
        } catch (final DataNotFoundException e) {
            // User not found, leave fields as null
        }

        return result;
    }

    @Override
    public ListDTO<DeskBookingDTO> readBookings(final UUID userId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        final List<DeskBooking> bookings = deskBookingsRepository.findByFilter(
                userId, deskId, startDate, endDate);

        final List<DeskBookingDTO> data = bookings.stream()
                .map(deskBookingMapper::toDTO)
                .toList();

        final Long dataCount = deskBookingsRepository.countByFilter(
                userId, deskId, startDate, endDate);

        return new ListDTO<>(data, dataCount);
    }

    @Override
    public void deleteBooking(final UUID id) throws DataNotFoundException {
        deskBookingsRepository.delete(id);
    }
}
