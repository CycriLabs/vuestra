package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DesksRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.control.FloorPlanLayouts.DeskMarker;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationsServiceImpl;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * In validate only mode, the rules are checked but nothing is written. Domain exceptions do not
 * roll back the transaction, so that a process may report them after a validating run.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidOrganizationException.class, InvalidFloorPlanException.class,
        FloorPlanVersionConflictException.class })
public class FloorPlansServiceImpl implements FloorPlansService {
    public static final String DESK_HAS_UPCOMING_BOOKINGS = "DESK_HAS_UPCOMING_BOOKINGS";

    private final FloorPlanMapper floorPlanMapper;
    private final DeskMapper deskMapper;
    private final DeskBookingMapper deskBookingMapper;
    private final FloorPlansRepository floorPlansRepository;
    private final DesksRepository desksRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final PersonsRepository personsRepository;
    private final OrganizationAccess organizationAccess;
    private final RequestExecutionContext requestExecutionContext;
    private final DeskBookingConfig deskBookingConfig;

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
    public FloorPlanDTO saveLayout(final UUID id, final SaveFloorPlanLayoutDTO dto)
            throws DataNotFoundException {
        final FloorPlan floorPlan = readAsAdmin(id);
        if (floorPlan.getVersion() != dto.getVersion()) {
            throw new FloorPlanVersionConflictException(MessageFormat.format(
                    "Floor plan \"{0}\" has been changed by someone else (version {1} instead of "
                            + "{2}).", id, floorPlan.getVersion(), dto.getVersion()));
        }

        final List<DeskMarker> markers = FloorPlanLayouts.deskMarkers(dto.getLayout());
        final Set<String> markerIds = markers.stream()
                .map(DeskMarker::markerId)
                .collect(Collectors.toSet());
        final List<Desk> removedDesks = floorPlan.getDesks().stream()
                .filter(desk -> !markerIds.contains(desk.getMarkerId()))
                .toList();
        requireNoUpcomingBookings(removedDesks);
        if (requestExecutionContext.isValidateOnly()) {
            return floorPlanMapper.toDTO(floorPlan);
        }

        for (final Desk desk : removedDesks) {
            desksRepository.delete(desk);
            floorPlan.getDesks().remove(desk);
        }
        final Map<String, Desk> desksByMarker = floorPlan.getDesks().stream()
                .collect(Collectors.toMap(Desk::getMarkerId, Function.identity()));
        for (final DeskMarker marker : markers) {
            final Desk desk = desksByMarker.get(marker.markerId());
            if (desk == null) {
                createDesk(floorPlan, marker);
            } else {
                applyMarker(desk, marker);
            }
        }
        floorPlan.setLayout(FloorPlanLayouts.normalize(dto.getLayout()));
        floorPlansRepository.update(floorPlan);
        floorPlan.getDesks().sort(Comparator.comparing(Desk::getDeskNumber));
        return floorPlanMapper.toDTO(floorPlan);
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
    public FloorPlanAvailabilityDTO readAvailability(final UUID floorPlanId,
            final LocalDate date) throws DataNotFoundException {
        readAsMember(floorPlanId);
        final UUID currentPersonId = organizationAccess.currentPersonId().orElse(null);
        final Map<UUID, List<DeskAvailabilityBookingDTO>> bookingsByDesk =
                deskBookingsRepository.findByFloorPlanAndDate(floorPlanId, date).stream()
                        .sorted(Comparator.comparing(DeskBooking::getSlot))
                        .collect(Collectors.groupingBy(booking -> booking.getDesk().getId(),
                                Collectors.mapping(booking -> new DeskAvailabilityBookingDTO(
                                        booking.getId(), booking.getSlot(),
                                        booking.getPerson().getId().equals(currentPersonId),
                                        deskBookingMapper.toPersonDTO(booking.getPerson())),
                                        Collectors.toList())));
        final List<DeskAvailabilityDTO> desks = desksRepository.findByFloorPlanId(floorPlanId)
                .stream()
                .map(desk -> new DeskAvailabilityDTO(desk.getId(), desk.getMarkerId(),
                        desk.getDeskNumber(), desk.isActive(),
                        bookingsByDesk.getOrDefault(desk.getId(), List.of())))
                .toList();
        return new FloorPlanAvailabilityDTO(date, deskBookingConfig.windowDays(), desks);
    }

    // Desk Booking Management
    @Override
    public DeskBookingDTO createBooking(final UUID organizationId,
            final CreateDeskBookingDTO dto) throws DataNotFoundException {
        final UUID personId = organizationAccess.requireCurrentPersonId();
        final Desk desk = desksRepository.readById(dto.getDeskId());
        final FloorPlan floorPlan = readAsMember(desk.getFloorPlan().getId());
        if (!floorPlan.getOrganization().getId().equals(organizationId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk with given ID \"{0}\" found", dto.getDeskId()));
        }
        OrganizationsServiceImpl.requireActive(floorPlan.getOrganization());
        final Person person = personsRepository.readById(personId);
        if (!requestExecutionContext.isValidateOnly()) {
            // the rules are checked under the locks, so parallel bookings see each other
            deskBookingsRepository.lockForBooking(person, desk);
        }

        DeskBookingRules.validateBooking(dto.getDate(), dto.getSlot(), new DeskBookingRules.Context(
                LocalDate.now(), deskBookingConfig.windowDays(), desk.isActive(),
                organizationAccess.isEmployed(floorPlan.getOrganization().getId(), personId,
                        dto.getDate()),
                slots(deskBookingsRepository.findByDeskAndDate(desk.getId(), dto.getDate())),
                slots(deskBookingsRepository.findByPersonAndDate(personId, dto.getDate()))));

        final DeskBooking entity = new DeskBooking();
        entity.setDesk(desk);
        entity.setPerson(person);
        entity.setBookingDate(dto.getDate());
        entity.setSlot(dto.getSlot());
        try {
            deskBookingsRepository.persist(entity);
        } catch (final DuplicateEntityKeyException e) {
            throw new InvalidFloorPlanException(DeskBookingRules.DESK_ALREADY_BOOKED,
                    e.getMessage());
        }
        return deskBookingMapper.toDTO(entity);
    }

    @Override
    public ListDTO<DeskBookingDTO> readMyBookings(final DeskBookingsRequestDTO request) {
        final DeskBookingsRequestDTO filter =
                request == null ? DeskBookingsRequestDTO.builder().build() : request;
        final LocalDate today = LocalDate.now();
        return organizationAccess.currentPersonId()
                .map(personId -> new ListDTO<>(
                        deskBookingsRepository.findByPerson(personId, filter, today).stream()
                                .map(deskBookingMapper::toDTO)
                                .toList(),
                        Long.valueOf(deskBookingsRepository.countByPerson(personId, filter,
                                today))))
                .orElseGet(() -> new ListDTO<>(List.of(), Long.valueOf(0)));
    }

    @Override
    public DeskBookingDTO readBooking(final UUID id) throws DataNotFoundException {
        return deskBookingMapper.toDTO(readOwnBooking(id));
    }

    @Override
    public void deleteBooking(final UUID id) throws DataNotFoundException {
        final DeskBooking booking = readOwnBooking(id);
        OrganizationsServiceImpl.requireActive(booking.getDesk().getFloorPlan().getOrganization());
        DeskBookingRules.validateCancellation(booking.getBookingDate(), LocalDate.now());
        deskBookingsRepository.delete(booking);
    }

    private DeskBooking readOwnBooking(final UUID id) throws DataNotFoundException {
        final DeskBooking booking = deskBookingsRepository.readById(id);
        final UUID personId = organizationAccess.requireCurrentPersonId();
        if (!booking.getPerson().getId().equals(personId)) {
            // bookings of others are not revealed
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk booking with given ID \"{0}\" found", id));
        }
        return booking;
    }

    private static List<DeskBookingSlot> slots(final List<DeskBooking> bookings) {
        return bookings.stream().map(DeskBooking::getSlot).toList();
    }

    private void createDesk(final FloorPlan floorPlan, final DeskMarker marker) {
        final Desk desk = new Desk();
        desk.setFloorPlan(floorPlan);
        desk.setMarkerId(marker.markerId());
        applyMarker(desk, marker);
        try {
            desksRepository.persist(desk);
        } catch (final DuplicateEntityKeyException e) {
            throw new InvalidFloorPlanException(FloorPlanLayouts.DESK_MARKER_DUPLICATE,
                    e.getMessage());
        }
        floorPlan.getDesks().add(desk);
    }

    private static void applyMarker(final Desk desk, final DeskMarker marker) {
        desk.setFloorId(marker.floorId());
        desk.setDeskNumber(marker.number());
        desk.setDescription(marker.description());
        desk.setActive(marker.active());
    }

    /**
     * Rejects deleting desks with bookings from today on; such desks are deactivated instead.
     */
    private void requireNoUpcomingBookings(final List<Desk> desks) {
        final Set<UUID> bookedDeskIds = deskBookingsRepository.findBookedDeskIds(
                desks.stream().map(Desk::getId).toList(), LocalDate.now());
        final List<APIErrorDetailDTO> errors = desks.stream()
                .filter(desk -> bookedDeskIds.contains(desk.getId()))
                .map(desk -> APIErrorDetailDTO.builder()
                        .errorCode(DESK_HAS_UPCOMING_BOOKINGS)
                        .source("desks." + desk.getMarkerId())
                        .detail(MessageFormat.format("Desk \"{0}\" has upcoming bookings and "
                                + "cannot be removed; deactivate it instead.",
                                desk.getDeskNumber()))
                        .value(desk.getMarkerId())
                        .build())
                .toList();
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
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
