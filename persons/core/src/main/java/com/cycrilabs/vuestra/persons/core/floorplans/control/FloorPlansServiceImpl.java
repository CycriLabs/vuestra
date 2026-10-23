package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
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
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DesksRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationsServiceImpl;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * In validate only mode, the rules are checked but nothing is written. Domain exceptions do not
 * roll back the transaction, so that a process may report them after a validating run.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidOrganizationException.class })
public class FloorPlansServiceImpl implements FloorPlansService {
    private final FloorPlanMapper floorPlanMapper;
    private final DeskMapper deskMapper;
    private final DeskBookingMapper deskBookingMapper;
    private final FloorPlansRepository floorPlansRepository;
    private final DesksRepository desksRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final PersonsRepository personsRepository;
    private final OrganizationAccess organizationAccess;

    // Floor Plan Management
    @Override
    public FloorPlanDTO createFloorPlan(final CreateFloorPlanDTO dto)
            throws DataNotFoundException {
        final Employment employment = organizationAccess.requireAdmin(dto.getOrganizationId());
        OrganizationsServiceImpl.requireActive(employment.getOrganization());
        final FloorPlan entity = new FloorPlan();
        entity.setOrganization(employment.getOrganization());
        entity.setName(dto.getName());
        entity.setBuilding(dto.getBuilding());
        floorPlansRepository.persist(entity);
        return floorPlanMapper.toDTO(entity);
    }

    @Override
    public ListDTO<FloorPlanDTO> readFloorPlans(final UUID organizationId)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final List<FloorPlan> floorPlans = floorPlansRepository.findByOrganizationId(
                organizationId);
        final Map<UUID, Long> deskCounts = floorPlansRepository.countDesks(
                floorPlans.stream().map(FloorPlan::getId).toList());
        final List<FloorPlanDTO> data = floorPlans.stream()
                .map(floorPlan -> floorPlanMapper.toSummaryDTO(floorPlan,
                        deskCounts.getOrDefault(floorPlan.getId(), 0L)))
                .toList();
        return new ListDTO<>(data, floorPlansRepository.countByOrganizationId(organizationId));
    }

    @Override
    public FloorPlanDTO readFloorPlan(final UUID id) throws DataNotFoundException {
        return floorPlanMapper.toDTO(readAsMember(id));
    }

    @Override
    public FloorPlanDTO updateFloorPlan(final UUID id, final UpdateFloorPlanDTO dto)
            throws DataNotFoundException {
        final FloorPlan entity = readAsAdmin(id);
        entity.setName(dto.getName());
        entity.setBuilding(dto.getBuilding());
        floorPlansRepository.update(entity);
        return floorPlanMapper.toDTO(entity);
    }

    @Override
    public void deleteFloorPlan(final UUID id) throws DataNotFoundException {
        floorPlansRepository.delete(readAsAdmin(id));
    }

    // Desks
    @Override
    public List<DeskDTO> readDesks(final UUID floorPlanId) throws DataNotFoundException {
        readAsMember(floorPlanId);
        return desksRepository.findByFloorPlanId(floorPlanId).stream()
                .map(deskMapper::toDTO)
                .toList();
    }

    // Desk Availability
    @Override
    public List<DeskAvailabilityDTO> checkDeskAvailability(final UUID floorPlanId,
            final LocalDate date) throws DataNotFoundException {
        readAsMember(floorPlanId);
        final Map<UUID, List<DeskBookingDTO>> bookingsByDesk =
                deskBookingsRepository.findByFloorPlanAndDate(floorPlanId, date).stream()
                        .map(deskBookingMapper::toDTO)
                        .collect(Collectors.groupingBy(DeskBookingDTO::getDeskId));
        return desksRepository.findByFloorPlanId(floorPlanId).stream()
                .map(desk -> new DeskAvailabilityDTO(desk.getId(), desk.getMarkerId(),
                        desk.getDeskNumber(), desk.isActive(),
                        bookingsByDesk.getOrDefault(desk.getId(), List.of())))
                .toList();
    }

    // Desk Booking Management
    @Override
    public DeskBookingDTO createBooking(final CreateDeskBookingDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Desk desk = desksRepository.readById(dto.getDeskId());
        final FloorPlan floorPlan = readAsMember(desk.getFloorPlan().getId());
        OrganizationsServiceImpl.requireActive(floorPlan.getOrganization());
        final boolean slotBooked = deskBookingsRepository
                .findByDeskAndDate(desk.getId(), dto.getDate()).stream()
                .anyMatch(booking -> booking.getSlot() == dto.getSlot());
        if (slotBooked) {
            throw new DuplicateEntityKeyException(MessageFormat.format(
                    "Desk is already booked on \"{0}\" ({1}).", dto.getDate(), dto.getSlot()));
        }

        final DeskBooking entity = new DeskBooking();
        entity.setDesk(desk);
        entity.setPerson(personsRepository.readById(dto.getPersonId()));
        entity.setBookingDate(dto.getDate());
        entity.setSlot(dto.getSlot());
        deskBookingsRepository.persist(entity);
        return deskBookingMapper.toDTO(entity);
    }

    @Override
    public ListDTO<DeskBookingDTO> readBookings(final UUID personId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        final List<DeskBookingDTO> data = deskBookingsRepository
                .findByFilter(personId, deskId, startDate, endDate).stream()
                .map(deskBookingMapper::toDTO)
                .toList();
        final Long dataCount = deskBookingsRepository.countByFilter(
                personId, deskId, startDate, endDate);
        return new ListDTO<>(data, dataCount);
    }

    @Override
    public void deleteBooking(final UUID id) throws DataNotFoundException {
        final DeskBooking booking = deskBookingsRepository.readById(id);
        final FloorPlan floorPlan = readAsMember(booking.getDesk().getFloorPlan().getId());
        OrganizationsServiceImpl.requireActive(floorPlan.getOrganization());
        deskBookingsRepository.delete(booking);
    }

    /**
     * The floor plan, if the current person is a member of its organization.
     */
    private FloorPlan readAsMember(final UUID id) throws DataNotFoundException {
        final FloorPlan floorPlan = floorPlansRepository.readById(id);
        organizationAccess.requireMember(floorPlan.getOrganization().getId());
        return floorPlan;
    }

    /**
     * The floor plan, if the current person is an admin or owner of its organization and the
     * organization is not archived.
     */
    private FloorPlan readAsAdmin(final UUID id) throws DataNotFoundException {
        final FloorPlan floorPlan = floorPlansRepository.readById(id);
        organizationAccess.requireAdmin(floorPlan.getOrganization().getId());
        OrganizationsServiceImpl.requireActive(floorPlan.getOrganization());
        return floorPlan;
    }
}
