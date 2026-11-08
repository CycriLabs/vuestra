package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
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
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingChangeDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingSettingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DesksRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlanClosuresRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.PropertyDefinitionsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.control.FloorPlanLayouts.DeskMarker;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.TeamsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationsServiceImpl;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.properties.ext.control.PropertyDefinitions;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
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
    public static final String CLOSURE_ENDS_BEFORE_START = "CLOSURE_ENDS_BEFORE_START";
    public static final String FLOOR_PLAN_TEAM_INVALID = "FLOOR_PLAN_TEAM_INVALID";
    public static final String DESK_TYPE_MISMATCH = "DESK_TYPE_MISMATCH";

    private final FloorPlanMapper floorPlanMapper;
    private final DeskMapper deskMapper;
    private final DeskBookingMapper deskBookingMapper;
    private final FloorPlanClosureMapper floorPlanClosureMapper;
    private final FloorPlansRepository floorPlansRepository;
    private final DesksRepository desksRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final DeskBookingSettingsRepository deskBookingSettingsRepository;
    private final FloorPlanClosuresRepository floorPlanClosuresRepository;
    private final PropertyDefinitionsRepository propertyDefinitionsRepository;
    private final TeamsRepository teamsRepository;
    private final PersonsRepository personsRepository;
    private final OrganizationAccess organizationAccess;
    private final RequestExecutionContext requestExecutionContext;
    private final DeskBookingPolicies deskBookingPolicies;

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
        applyBookingRules(entity, dto.getBookableWeekdays(), dto.getCapacityPercent());
        floorPlansRepository.persist(entity);
        return toDTO(entity);
    }

    @Override
    public ListDTO<FloorPlanDTO> readFloorPlans(final UUID organizationId)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final boolean admin = organizationAccess.isAdmin(organizationId);
        final Set<UUID> teams = admin ? Set.of() : currentTeams(organizationId);
        final List<FloorPlan> floorPlans = floorPlansRepository.findByOrganizationId(
                        organizationId).stream()
                .filter(floorPlan -> admin || DeskAccess.maySee(teams, teamIds(floorPlan),
                        floorPlan.isHiddenFromOthers()))
                .toList();
        final Map<UUID, Map<DeskType, Long>> deskCounts = floorPlansRepository.countDesks(
                floorPlans.stream().map(FloorPlan::getId).toList());
        final Map<UUID, List<FloorPlanClosureDTO>> closures = currentClosures(
                floorPlans.stream().map(FloorPlan::getId).toList());
        final List<FloorPlanDTO> data = floorPlans.stream()
                .map(floorPlan -> {
                    final Map<DeskType, Long> counts = deskCounts.getOrDefault(
                            floorPlan.getId(), Map.of());
                    final FloorPlanDTO summary = floorPlanMapper.toSummaryDTO(floorPlan,
                            counts.getOrDefault(DeskType.DESK, 0L),
                            counts.getOrDefault(DeskType.PARKING_SPACE, 0L),
                            counts.getOrDefault(DeskType.MEETING_ROOM, 0L));
                    summary.setClosures(closures.getOrDefault(floorPlan.getId(), List.of()));
                    return summary;
                })
                .toList();
        return new ListDTO<>(data, (long) data.size());
    }

    @Override
    public FloorPlanDTO readFloorPlan(final UUID id) throws DataNotFoundException {
        return toDTO(readAsMember(id));
    }

    @Override
    public FloorPlanDTO updateFloorPlan(final UUID id, final UpdateFloorPlanDTO dto)
            throws DataNotFoundException {
        final FloorPlan entity = readAsAdmin(id);
        entity.setName(dto.getName());
        entity.setBuilding(dto.getBuilding());
        applyBookingRules(entity, dto.getBookableWeekdays(), dto.getCapacityPercent());
        if (dto.getTeamIds() != null) {
            entity.setTeams(teamsOf(entity.getOrganization().getId(), dto.getTeamIds()));
        }
        if (dto.getHiddenFromOthers() != null) {
            entity.setHiddenFromOthers(dto.getHiddenFromOthers());
        }
        floorPlansRepository.update(entity);
        return toDTO(entity);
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

        final UUID organizationId = floorPlan.getOrganization().getId();
        final Map<UUID, Team> teams = teamsRepository.findByOrganization(organizationId).stream()
                .collect(Collectors.toMap(Team::getId, Function.identity()));
        final Map<DeskType, List<PropertyDefinitionDTO>> properties = new EnumMap<>(
                DeskType.class);
        for (final DeskType type : DeskType.values()) {
            properties.put(type, PropertyDefinitions.toDTOs(
                    propertyDefinitionsRepository.findByOrganization(organizationId,
                            type.propertyEntityType())));
        }
        final List<DeskMarker> markers = FloorPlanLayouts.deskMarkers(dto.getLayout(),
                properties, teams.keySet());
        final Set<String> markerIds = markers.stream()
                .map(DeskMarker::markerId)
                .collect(Collectors.toSet());
        final List<Desk> removedDesks = floorPlan.getDesks().stream()
                .filter(desk -> !markerIds.contains(desk.getMarkerId()))
                .toList();
        requireNoUpcomingBookings(removedDesks);
        requireNoUpcomingBookingsOnTypeChange(floorPlan.getDesks(), markers);
        if (requestExecutionContext.isValidateOnly()) {
            return toDTO(floorPlan);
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
                createDesk(floorPlan, marker, teams);
            } else {
                applyMarker(desk, marker, teams);
            }
        }
        // the layout keeps only the values of defined properties, like the desks
        final Map<String, Object> layout = FloorPlanLayouts.normalize(dto.getLayout());
        floorPlan.setLayout(FloorPlanLayouts.replaceDeskProperties(layout,
                (type, values) -> PropertyValues.normalize(properties.get(type), values))
                .orElse(layout));
        floorPlansRepository.update(floorPlan);
        floorPlan.getDesks().sort(Comparator.comparing(Desk::getDeskNumber));
        return toDTO(floorPlan);
    }

    @Override
    public List<DeskBookingDTO> deleteFloorPlan(final UUID id) throws DataNotFoundException {
        final FloorPlan floorPlan = readAsAdmin(id);
        final List<DeskBookingDTO> upcoming =
                deskBookingsRepository.findByFloorPlanFrom(id, LocalDate.now()).stream()
                        .map(deskBookingMapper::toDTO)
                        .toList();
        floorPlansRepository.delete(floorPlan);
        return upcoming;
    }

    // Desks
    @Override
    public List<DeskDTO> readDesks(final UUID floorPlanId) throws DataNotFoundException {
        readAsMember(floorPlanId);
        return desksRepository.findByFloorPlanId(floorPlanId).stream()
                .map(deskMapper::toDTO)
                .toList();
    }

    // Floor Plan Closures
    @Override
    public List<FloorPlanClosureDTO> readClosures(final UUID floorPlanId)
            throws DataNotFoundException {
        readAsMember(floorPlanId);
        return floorPlanClosuresRepository.findByFloorPlanId(floorPlanId).stream()
                .map(floorPlanClosureMapper::toDTO)
                .toList();
    }

    @Override
    public FloorPlanClosureDTO createClosure(final UUID floorPlanId,
            final CreateFloorPlanClosureDTO dto) throws DataNotFoundException {
        final FloorPlan floorPlan = readAsAdmin(floorPlanId);
        if (dto.getUntil().isBefore(dto.getFrom())) {
            throw new InvalidFloorPlanException(List.of(APIErrorDetailDTO.builder()
                    .errorCode(CLOSURE_ENDS_BEFORE_START)
                    .source("until")
                    .detail("A closure cannot end before it starts.")
                    .value(dto.getUntil())
                    .build()));
        }
        final FloorPlanClosure entity = new FloorPlanClosure();
        entity.setFloorPlan(floorPlan);
        entity.setFrom(dto.getFrom());
        entity.setUntil(dto.getUntil());
        entity.setReason(dto.getReason() == null || dto.getReason().isBlank()
                ? null : dto.getReason().strip());
        floorPlanClosuresRepository.persist(entity);
        return floorPlanClosureMapper.toDTO(entity);
    }

    @Override
    public void deleteClosure(final UUID floorPlanId, final UUID closureId)
            throws DataNotFoundException {
        readAsAdmin(floorPlanId);
        final FloorPlanClosure closure = floorPlanClosuresRepository.readById(closureId);
        if (!closure.getFloorPlan().getId().equals(floorPlanId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No floor plan closure with given ID \"{0}\" found", closureId));
        }
        floorPlanClosuresRepository.delete(closure);
    }

    // Desk Booking Settings
    @Override
    public DeskBookingSettingsDTO readDeskBookingSettings(final UUID organizationId)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        return toDTO(organizationId, deskBookingPolicies.settingsOf(organizationId));
    }

    @Override
    public DeskBookingSettingsDTO updateDeskBookingSettings(final UUID organizationId,
            final UpdateDeskBookingSettingsDTO dto) throws DataNotFoundException {
        final Employment employment = organizationAccess.requireAdmin(organizationId);
        OrganizationsServiceImpl.requireActive(employment.getOrganization());
        final DeskBookingSettings settings = deskBookingPolicies.settingsOf(organizationId);
        settings.setOrganization(employment.getOrganization());
        settings.setWindowDays(dto.getWindowDays());
        settings.setMaxUpcomingBookings(dto.getMaxUpcomingBookings());
        if (dto.getMaxUpcomingParkingBookings() != null) {
            settings.setMaxUpcomingParkingBookings(
                    dto.getMaxUpcomingParkingBookings().intValue());
        }
        settings.setCancellationCutoffDays(dto.getCancellationCutoffDays());
        if (dto.getRecurringBookingsEnabled() != null) {
            settings.setRecurringBookingsEnabled(dto.getRecurringBookingsEnabled().booleanValue());
        }
        if (dto.getSeriesHorizonDays() != null) {
            settings.setSeriesHorizonDays(dto.getSeriesHorizonDays().intValue());
        }
        if (dto.getBookerNamesVisible() != null) {
            settings.setBookerNamesVisible(dto.getBookerNamesVisible().booleanValue());
        }
        if (dto.getPresenceReportEnabled() != null) {
            settings.setPresenceReportEnabled(dto.getPresenceReportEnabled().booleanValue());
        }
        deskBookingSettingsRepository.save(settings);
        return toDTO(organizationId, settings);
    }

    // Desk Availability
    @Override
    public FloorPlanAvailabilityDTO readAvailability(final UUID floorPlanId,
            final LocalDate date, final UUID personId, final DeskType type)
            throws DataNotFoundException {
        final FloorPlan floorPlan = readAsMember(floorPlanId);
        final UUID organizationId = floorPlan.getOrganization().getId();
        final UUID currentPersonId = organizationAccess.currentPersonId().orElse(null);
        final UUID viewedPersonId = personId == null ? currentPersonId : personId;
        if (viewedPersonId != null && !viewedPersonId.equals(currentPersonId)) {
            organizationAccess.requireAdmin(organizationId);
        }
        final Set<UUID> viewedTeams = viewedPersonId == null ? Set.of()
                : Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                        viewedPersonId));
        final List<UUID> floorPlanTeams = teamIds(floorPlan);
        final DeskBookingSettings settings = deskBookingPolicies.settingsOf(organizationId);
        final boolean namesVisible = DeskBookingPrivacy.showsBookerNames(settings,
                organizationAccess.isAdmin(organizationId));
        final Map<UUID, List<DeskAvailabilityBookingDTO>> bookingsByDesk =
                deskBookingsRepository.findByFloorPlanAndDate(floorPlanId, date).stream()
                        .filter(booking -> booking.getDesk().getType() == type)
                        .sorted(Comparator.comparing(DeskBooking::getSlot))
                        .collect(Collectors.groupingBy(booking -> booking.getDesk().getId(),
                                Collectors.mapping(booking -> {
                                    final boolean mine = booking.getPerson().getId()
                                            .equals(currentPersonId);
                                    return new DeskAvailabilityBookingDTO(booking.getId(),
                                            booking.getSlot(), mine,
                                            DeskBookingPrivacy.showsBooker(namesVisible, mine)
                                                    ? deskBookingMapper.toPersonDTO(
                                                            booking.getPerson())
                                                    : null);
                                }, Collectors.toList())));
        final List<Desk> desks = desksRepository.findByFloorPlanId(floorPlanId).stream()
                .filter(desk -> desk.getType() == type)
                .toList();
        final LocalDate today = LocalDate.now();
        final LocalDate windowEnd = today.plusDays(settings.getWindowDays());
        final List<FloorPlanClosureDTO> closures = floorPlanClosuresRepository.findOverlapping(
                        List.of(floorPlanId), date.isBefore(today) ? date : today,
                        date.isAfter(windowEnd) ? date : windowEnd).stream()
                .map(floorPlanClosureMapper::toDTO)
                .toList();
        final int capacity = DeskBookingCapacity.capacity(
                (int) desks.stream().filter(Desk::isActive).count(),
                type == DeskType.MEETING_ROOM ? DeskBookingCapacity.NO_CAP
                        : floorPlan.getCapacityPercent());
        return new FloorPlanAvailabilityDTO(date, settings.getWindowDays(),
                floorPlanMapper.weekdays(floorPlan.getBookableWeekdays()), closures,
                DeskBookingCapacity.perSlot(capacity,
                        deskBookingsRepository.countByFloorPlanAndDatePerSlot(floorPlanId, date,
                                type)),
                DeskBookingPolicies.maxUpcomingBookings(settings, type),
                currentPersonId == null ? 0
                        : deskBookingsRepository.countUpcoming(currentPersonId, organizationId,
                                today, type),
                settings.getCancellationCutoffDays(),
                desks.stream()
                        .map(desk -> new DeskAvailabilityDTO(desk.getId(), desk.getMarkerId(),
                                desk.getDeskNumber(), desk.getType(), desk.getCapacity(),
                                desk.isActive(), desk.getProperties(),
                                !DeskAccess.mayBook(viewedTeams, floorPlanTeams,
                                        desk.getTeams().stream().map(Team::getId).toList()),
                                bookingsByDesk.getOrDefault(desk.getId(), List.of())))
                        .toList());
    }

    // Desk Booking Management
    @Override
    public DeskBookingDTO createBooking(final UUID organizationId,
            final CreateDeskBookingDTO dto) throws DataNotFoundException {
        final UUID currentPersonId = organizationAccess.requireCurrentPersonId();
        final UUID personId = dto.getPersonId() == null ? currentPersonId : dto.getPersonId();
        final boolean onBehalf = !personId.equals(currentPersonId);
        final Desk desk = desksRepository.readById(dto.getDeskId());
        final FloorPlan floorPlan = readAsMember(desk.getFloorPlan().getId());
        if (!floorPlan.getOrganization().getId().equals(organizationId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk with given ID \"{0}\" found", dto.getDeskId()));
        }
        OrganizationsServiceImpl.requireActive(floorPlan.getOrganization());
        if (onBehalf) {
            organizationAccess.requireAdmin(organizationId);
        }
        final Person person = personsRepository.readById(personId);
        if (!requestExecutionContext.isValidateOnly()) {
            // the rules are checked under the locks, so parallel bookings see each other
            deskBookingsRepository.lockForBooking(person, desk, floorPlan);
        }

        final LocalDate today = LocalDate.now();
        final DeskBookingSettings settings = deskBookingPolicies.settingsOf(organizationId);
        DeskBookingRules.validateBooking(dto.getDate(), dto.getSlot(), new DeskBookingRules.Context(
                today, settings.getWindowDays(), desk.isActive(),
                organizationAccess.isEmployed(organizationId, personId, dto.getDate()),
                slots(deskBookingsRepository.findByDeskAndDate(desk.getId(), dto.getDate())),
                slots(deskBookingsRepository.findByPersonAndDate(personId, dto.getDate(),
                        desk.getType())),
                deskBookingPolicies.policy(floorPlan, dto.getDate(), settings,
                        deskBookingsRepository.countUpcoming(personId, organizationId, today,
                                desk.getType()), desk.getType()),
                onBehalf));
        if (!DeskAccess.mayBook(Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                personId)), teamIds(floorPlan), desk.getTeams().stream().map(Team::getId)
                .toList())) {
            throw new InvalidFloorPlanException(DeskAccess.DESK_RESTRICTED, MessageFormat.format(
                    "Desk \"{0}\" is reserved for other teams.", desk.getDeskNumber()));
        }

        final DeskBooking entity = new DeskBooking();
        entity.setDesk(desk);
        entity.setPerson(person);
        entity.setCreatedBy(onBehalf ? personsRepository.readById(currentPersonId) : person);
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
    public ListDTO<DeskBookingDTO> readOrganizationBookings(final UUID organizationId,
            final DeskBookingsRequestDTO request) throws DataNotFoundException {
        organizationAccess.requireAdmin(organizationId);
        final DeskBookingsRequestDTO filter =
                request == null ? DeskBookingsRequestDTO.builder().build() : request;
        final LocalDate today = LocalDate.now();
        return new ListDTO<>(
                deskBookingsRepository.findByOrganization(organizationId, filter, today).stream()
                        .map(deskBookingMapper::toDTO)
                        .toList(),
                Long.valueOf(deskBookingsRepository.countByOrganization(organizationId, filter,
                        today)));
    }

    @Override
    public DeskBookingDTO readBooking(final UUID id) throws DataNotFoundException {
        return deskBookingMapper.toDTO(readAccessibleBooking(id));
    }

    @Override
    public DeskBookingChangeDTO updateBooking(final UUID id, final UpdateDeskBookingDTO dto)
            throws DataNotFoundException {
        final DeskBooking booking = readAccessibleBooking(id);
        final UUID organizationId = booking.getDesk().getFloorPlan().getOrganization().getId();
        OrganizationsServiceImpl.requireActive(booking.getDesk().getFloorPlan().getOrganization());
        final LocalDate today = LocalDate.now();
        final boolean own = booking.getPerson().getId()
                .equals(organizationAccess.requireCurrentPersonId());
        final DeskBookingSettings settings = deskBookingPolicies.settingsOf(organizationId);
        if (booking.getBookingDate().isBefore(today)) {
            throw new InvalidFloorPlanException(DeskBookingRules.DESK_BOOKING_NOT_UPCOMING,
                    "Past bookings cannot be changed.");
        }
        if (own) {
            // moving an own booking frees its original date like cancelling it
            DeskBookingRules.validateCancellation(booking.getBookingDate(), today,
                    settings.getCancellationCutoffDays());
        }
        final Desk desk = desksRepository.readById(dto.getDeskId());
        final FloorPlan floorPlan = own ? readAsMember(desk.getFloorPlan().getId())
                : desk.getFloorPlan();
        if (!floorPlan.getOrganization().getId().equals(organizationId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk with given ID \"{0}\" found", dto.getDeskId()));
        }
        if (desk.getType() != booking.getDesk().getType()) {
            throw new InvalidFloorPlanException(DESK_TYPE_MISMATCH, MessageFormat.format(
                    "The booking of a {0} cannot be moved to a {1}.",
                    typeName(booking.getDesk().getType()), typeName(desk.getType())));
        }
        final Person person = booking.getPerson();
        if (!requestExecutionContext.isValidateOnly()) {
            deskBookingsRepository.lockForBooking(person, desk, floorPlan);
        }

        // the booking itself does not count against the new desk, date and slot
        final DeskBookingRules.Policy policy = deskBookingPolicies.policy(floorPlan,
                dto.getDate(), settings,
                deskBookingsRepository.countUpcoming(person.getId(), organizationId, today,
                        desk.getType()) - 1, desk.getType());
        final Map<DeskBookingSlot, Long> planBookings = new EnumMap<>(DeskBookingSlot.class);
        planBookings.putAll(policy.planBookings());
        if (booking.getDesk().getFloorPlan().getId().equals(floorPlan.getId())
                && booking.getBookingDate().equals(dto.getDate())) {
            planBookings.computeIfPresent(booking.getSlot(), (slot, count) -> count - 1);
        }
        DeskBookingRules.validateBooking(dto.getDate(), dto.getSlot(), new DeskBookingRules.Context(
                today, settings.getWindowDays(), desk.isActive(),
                organizationAccess.isEmployed(organizationId, person.getId(), dto.getDate()),
                slotsWithout(deskBookingsRepository.findByDeskAndDate(desk.getId(),
                        dto.getDate()), booking),
                slotsWithout(deskBookingsRepository.findByPersonAndDate(person.getId(),
                        dto.getDate(), desk.getType()), booking),
                new DeskBookingRules.Policy(policy.bookableWeekdays(), policy.closures(),
                        policy.capacity(), planBookings, policy.maxUpcomingBookings(),
                        policy.upcomingBookings()),
                !own));
        if (!DeskAccess.mayBook(Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                person.getId())), teamIds(floorPlan), desk.getTeams().stream().map(Team::getId)
                .toList())) {
            throw new InvalidFloorPlanException(DeskAccess.DESK_RESTRICTED, MessageFormat.format(
                    "Desk \"{0}\" is reserved for other teams.", desk.getDeskNumber()));
        }

        final DeskBookingDTO before = deskBookingMapper.toDTO(booking);
        if (requestExecutionContext.isValidateOnly()) {
            return new DeskBookingChangeDTO(before, before);
        }
        if (booking.getSeries() != null) {
            // the series keeps its recurrence; the moved date becomes a single booking
            booking.getSeries().incrementSequence();
            booking.setSeries(null);
        }
        if (!booking.getBookingDate().equals(dto.getDate())) {
            // the reminder belongs to the new date
            booking.setRemindedAt(null);
        }
        booking.setDesk(desk);
        booking.setBookingDate(dto.getDate());
        booking.setSlot(dto.getSlot());
        booking.incrementSequence();
        try {
            deskBookingsRepository.update(booking);
        } catch (final DuplicateEntityKeyException e) {
            throw new InvalidFloorPlanException(DeskBookingRules.DESK_ALREADY_BOOKED,
                    e.getMessage());
        }
        return new DeskBookingChangeDTO(before, deskBookingMapper.toDTO(booking));
    }

    @Override
    public void deleteBooking(final UUID id) throws DataNotFoundException {
        final DeskBooking booking = readAccessibleBooking(id);
        final Person organization = booking.getDesk().getFloorPlan().getOrganization();
        OrganizationsServiceImpl.requireActive(organization);
        final boolean own = booking.getPerson().getId()
                .equals(organizationAccess.requireCurrentPersonId());
        // admins cancelling the bookings of others are not limited by the cutoff
        DeskBookingRules.validateCancellation(booking.getBookingDate(), LocalDate.now(),
                own ? deskBookingPolicies.settingsOf(organization.getId())
                        .getCancellationCutoffDays() : 0);
        if (booking.getSeries() != null && !requestExecutionContext.isValidateOnly()) {
            // the calendar event of the series loses this date
            booking.getSeries().incrementSequence();
        }
        deskBookingsRepository.delete(booking);
    }

    /**
     * A booking of the current person, or of the organization of which the current person is an
     * admin or owner. Other bookings are not revealed.
     */
    private DeskBooking readAccessibleBooking(final UUID id) throws DataNotFoundException {
        final DeskBooking booking = deskBookingsRepository.readById(id);
        final UUID personId = organizationAccess.requireCurrentPersonId();
        if (booking.getPerson().getId().equals(personId)) {
            return booking;
        }
        final UUID organizationId = booking.getDesk().getFloorPlan().getOrganization().getId();
        if (!organizationAccess.isAdmin(organizationId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk booking with given ID \"{0}\" found", id));
        }
        return booking;
    }

    private static List<DeskBookingSlot> slots(final List<DeskBooking> bookings) {
        return bookings.stream().map(DeskBooking::getSlot).toList();
    }

    private static List<DeskBookingSlot> slotsWithout(final List<DeskBooking> bookings,
            final DeskBooking excluded) {
        return bookings.stream()
                .filter(booking -> !booking.getId().equals(excluded.getId()))
                .map(DeskBooking::getSlot)
                .toList();
    }

    private void createDesk(final FloorPlan floorPlan, final DeskMarker marker,
            final Map<UUID, Team> teams) {
        final Desk desk = new Desk();
        desk.setFloorPlan(floorPlan);
        desk.setMarkerId(marker.markerId());
        applyMarker(desk, marker, teams);
        try {
            desksRepository.persist(desk);
        } catch (final DuplicateEntityKeyException e) {
            throw new InvalidFloorPlanException(FloorPlanLayouts.DESK_MARKER_DUPLICATE,
                    e.getMessage());
        }
        floorPlan.getDesks().add(desk);
    }

    private static void applyMarker(final Desk desk, final DeskMarker marker,
            final Map<UUID, Team> teams) {
        desk.setFloorId(marker.floorId());
        desk.setDeskNumber(marker.number());
        desk.setType(marker.type());
        desk.setCapacity(marker.capacity());
        desk.setDescription(marker.description());
        desk.setActive(marker.active());
        if (!marker.properties().equals(desk.getProperties())) {
            desk.setProperties(marker.properties());
        }
        final Set<UUID> current = desk.getTeams().stream().map(Team::getId)
                .collect(Collectors.toSet());
        if (!marker.teams().equals(current)) {
            desk.setTeams(marker.teams().stream().map(teams::get)
                    .collect(Collectors.toCollection(HashSet::new)));
        }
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
     * Rejects changing the type of desks with bookings from today on, which would turn e.g. a
     * desk booking into a parking booking.
     */
    private void requireNoUpcomingBookingsOnTypeChange(final List<Desk> desks,
            final List<DeskMarker> markers) {
        final Map<String, DeskType> types = markers.stream()
                .collect(Collectors.toMap(DeskMarker::markerId, DeskMarker::type));
        final List<Desk> changed = desks.stream()
                .filter(desk -> types.containsKey(desk.getMarkerId())
                        && types.get(desk.getMarkerId()) != desk.getType())
                .toList();
        final Set<UUID> bookedDeskIds = deskBookingsRepository.findBookedDeskIds(
                changed.stream().map(Desk::getId).toList(), LocalDate.now());
        final List<APIErrorDetailDTO> errors = changed.stream()
                .filter(desk -> bookedDeskIds.contains(desk.getId()))
                .map(desk -> APIErrorDetailDTO.builder()
                        .errorCode(DESK_HAS_UPCOMING_BOOKINGS)
                        .source("desks." + desk.getMarkerId())
                        .detail(MessageFormat.format("Desk \"{0}\" has upcoming bookings; its "
                                + "type cannot be changed.", desk.getDeskNumber()))
                        .value(desk.getMarkerId())
                        .build())
                .toList();
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
    }

    private static String typeName(final DeskType type) {
        return switch (type) {
            case DESK -> "desk";
            case PARKING_SPACE -> "parking space";
            case MEETING_ROOM -> "meeting room";
        };
    }

    /**
     * The floor plan with its closures that end today or later.
     */
    private FloorPlanDTO toDTO(final FloorPlan floorPlan) {
        final FloorPlanDTO dto = floorPlanMapper.toDTO(floorPlan);
        dto.setClosures(floorPlan.getId() == null ? List.of()
                : currentClosures(List.of(floorPlan.getId()))
                        .getOrDefault(floorPlan.getId(), List.of()));
        return dto;
    }

    /**
     * Closures of the floor plans that end today or later, per floor plan.
     */
    private Map<UUID, List<FloorPlanClosureDTO>> currentClosures(
            final Collection<UUID> floorPlanIds) {
        return floorPlanClosuresRepository.findEndingFrom(floorPlanIds, LocalDate.now())
                .stream()
                .map(floorPlanClosureMapper::toDTO)
                .collect(Collectors.groupingBy(FloorPlanClosureDTO::getFloorPlanId));
    }

    private static void applyBookingRules(final FloorPlan floorPlan,
            final Set<DayOfWeek> bookableWeekdays, final Integer capacityPercent) {
        if (bookableWeekdays != null) {
            floorPlan.setBookableWeekdays(EnumSet.copyOf(bookableWeekdays));
        }
        if (capacityPercent != null) {
            floorPlan.setCapacityPercent(capacityPercent.intValue());
        }
    }

    private static DeskBookingSettingsDTO toDTO(final UUID organizationId,
            final DeskBookingSettings settings) {
        final DeskBookingSettingsDTO dto = new DeskBookingSettingsDTO();
        dto.setOrganizationId(organizationId);
        dto.setWindowDays(settings.getWindowDays());
        dto.setMaxUpcomingBookings(settings.getMaxUpcomingBookings());
        dto.setMaxUpcomingParkingBookings(settings.getMaxUpcomingParkingBookings());
        dto.setCancellationCutoffDays(settings.getCancellationCutoffDays());
        dto.setRecurringBookingsEnabled(settings.isRecurringBookingsEnabled());
        dto.setSeriesHorizonDays(settings.getSeriesHorizonDays());
        dto.setBookerNamesVisible(settings.isBookerNamesVisible());
        dto.setPresenceReportEnabled(settings.isPresenceReportEnabled());
        return dto;
    }

    /**
     * The floor plan, if the current person is a member of its organization.
     */
    private FloorPlan readAsMember(final UUID id) throws DataNotFoundException {
        final FloorPlan floorPlan = floorPlansRepository.readById(id);
        final UUID organizationId = floorPlan.getOrganization().getId();
        organizationAccess.requireMember(organizationId);
        if (floorPlan.isHiddenFromOthers() && !organizationAccess.isAdmin(organizationId)
                && !DeskAccess.maySee(currentTeams(organizationId), teamIds(floorPlan), true)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No floor plan with given ID \"{0}\" found", id));
        }
        return floorPlan;
    }

    /**
     * The teams of the current person within the organization.
     */
    private Set<UUID> currentTeams(final UUID organizationId) {
        return organizationAccess.currentPersonId()
                .map(personId -> Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                        personId)))
                .orElse(Set.of());
    }

    private static List<UUID> teamIds(final FloorPlan floorPlan) {
        return floorPlan.getTeams().stream().map(Team::getId).toList();
    }

    /**
     * The teams of the organization with the given IDs.
     */
    private Set<Team> teamsOf(final UUID organizationId, final Set<UUID> teamIds) {
        final Map<UUID, Team> teams = teamsRepository.findByOrganization(organizationId).stream()
                .collect(Collectors.toMap(Team::getId, Function.identity()));
        final List<APIErrorDetailDTO> errors = teamIds.stream()
                .filter(teamId -> !teams.containsKey(teamId))
                .map(teamId -> APIErrorDetailDTO.builder()
                        .errorCode(FLOOR_PLAN_TEAM_INVALID)
                        .source("teamIds")
                        .detail(MessageFormat.format("Team \"{0}\" is no team of the "
                                + "organization.", teamId))
                        .value(teamId)
                        .build())
                .toList();
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
        return teamIds.stream().map(teams::get).collect(Collectors.toCollection(HashSet::new));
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
