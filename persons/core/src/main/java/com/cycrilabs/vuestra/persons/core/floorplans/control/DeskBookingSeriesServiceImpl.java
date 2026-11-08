package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingFrequency;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingOccurrenceDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingSeriesRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DesksRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSeries;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.TeamsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationsServiceImpl;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * In validate only mode, the rules are checked but nothing is written, like in
 * {@link FloorPlansServiceImpl}.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidOrganizationException.class, InvalidFloorPlanException.class })
public class DeskBookingSeriesServiceImpl implements DeskBookingSeriesService {
    public static final String RECURRING_BOOKINGS_DISABLED = "RECURRING_BOOKINGS_DISABLED";
    public static final String SERIES_END_BEFORE_START = "SERIES_END_BEFORE_START";
    public static final String SERIES_OUTSIDE_HORIZON = "SERIES_OUTSIDE_HORIZON";
    public static final String SERIES_WEEKDAYS_REQUIRED = "SERIES_WEEKDAYS_REQUIRED";
    public static final String SERIES_HAS_NO_VALID_OCCURRENCE = "SERIES_HAS_NO_VALID_OCCURRENCE";

    private final DeskBookingMapper deskBookingMapper;
    private final DesksRepository desksRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final DeskBookingSeriesRepository deskBookingSeriesRepository;
    private final EmploymentsRepository employmentsRepository;
    private final TeamsRepository teamsRepository;
    private final PersonsRepository personsRepository;
    private final OrganizationAccess organizationAccess;
    private final DeskBookingPolicies deskBookingPolicies;
    private final RequestExecutionContext requestExecutionContext;

    /**
     * A checked request for a series: who books which desk for whom.
     */
    private record Request(CreateDeskBookingSeriesDTO dto, UUID organizationId, Desk desk,
                           FloorPlan floorPlan, UUID currentPersonId, UUID personId,
                           boolean onBehalf, DeskBookingSettings settings, LocalDate today) {
    }

    @Override
    public List<DeskBookingOccurrenceDTO> previewSeries(final UUID organizationId,
            final CreateDeskBookingSeriesDTO dto) throws DataNotFoundException {
        return occurrences(request(organizationId, dto));
    }

    @Override
    public DeskBookingSeriesDTO createSeries(final UUID organizationId,
            final CreateDeskBookingSeriesDTO dto) throws DataNotFoundException {
        final Request request = request(organizationId, dto);
        final Person person = personsRepository.readById(request.personId());
        if (!requestExecutionContext.isValidateOnly()) {
            // the rules are checked under the locks, so parallel bookings see each other
            deskBookingsRepository.lockForBooking(person, request.desk(), request.floorPlan());
        }
        final List<DeskBookingOccurrenceDTO> occurrences = occurrences(request);
        if (occurrences.stream().noneMatch(DeskBookingOccurrenceDTO::isBookable)) {
            throw new InvalidFloorPlanException(SERIES_HAS_NO_VALID_OCCURRENCE,
                    "No date of the series can be booked.");
        }

        final Person createdBy = request.onBehalf()
                ? personsRepository.readById(request.currentPersonId()) : person;
        final DeskBookingSeries series = new DeskBookingSeries();
        series.setDesk(request.desk());
        series.setPerson(person);
        series.setCreatedBy(createdBy);
        series.setSlot(dto.getSlot());
        series.setStartDate(dto.getStartDate());
        series.setEndDate(dto.getEndDate());
        series.setFrequency(dto.getFrequency());
        series.setInterval(dto.getInterval());
        series.setWeekdays(dto.getFrequency() == DeskBookingFrequency.WEEKLY
                ? EnumSet.copyOf(dto.getWeekdays()) : EnumSet.noneOf(DayOfWeek.class));
        deskBookingSeriesRepository.persist(series);

        final List<DeskBooking> bookings = new ArrayList<>();
        for (final DeskBookingOccurrenceDTO occurrence : occurrences) {
            if (!occurrence.isBookable()) {
                continue;
            }
            final DeskBooking booking = new DeskBooking();
            booking.setDesk(request.desk());
            booking.setPerson(person);
            booking.setCreatedBy(createdBy);
            booking.setBookingDate(occurrence.date());
            booking.setSlot(dto.getSlot());
            booking.setSeries(series);
            try {
                deskBookingsRepository.persist(booking);
            } catch (final DuplicateEntityKeyException e) {
                throw new InvalidFloorPlanException(DeskBookingRules.DESK_ALREADY_BOOKED,
                        e.getMessage());
            }
            bookings.add(booking);
        }
        final DeskBookingSeriesDTO result = toDTO(series, bookings);
        result.setSkipped(occurrences.stream()
                .filter(occurrence -> !occurrence.isBookable())
                .toList());
        return result;
    }

    @Override
    public DeskBookingSeriesDTO readSeries(final UUID id) throws DataNotFoundException {
        final DeskBookingSeries series = readAccessibleSeries(id);
        return toDTO(series, deskBookingsRepository.findBySeries(id, null));
    }

    @Override
    public List<DeskBookingDTO> deleteSeries(final UUID id) throws DataNotFoundException {
        final DeskBookingSeries series = readAccessibleSeries(id);
        final Person organization = series.getDesk().getFloorPlan().getOrganization();
        OrganizationsServiceImpl.requireActive(organization);
        final LocalDate today = LocalDate.now();
        final boolean own = series.getPerson().getId()
                .equals(organizationAccess.requireCurrentPersonId());
        // admins cancelling the bookings of others are not limited by the cutoff
        final LocalDate from = own ? today.plusDays(
                deskBookingPolicies.settingsOf(organization.getId()).getCancellationCutoffDays())
                : today;
        final List<DeskBooking> cancelled = deskBookingsRepository.findBySeries(id, from);
        final List<DeskBookingDTO> result = cancelled.stream()
                .map(deskBookingMapper::toDTO)
                .toList();
        for (final DeskBooking booking : cancelled) {
            deskBookingsRepository.delete(booking);
        }
        if (!cancelled.isEmpty() && !requestExecutionContext.isValidateOnly()) {
            series.incrementSequence();
            deskBookingSeriesRepository.update(series);
        }
        return result;
    }

    /**
     * A series of the current person, or of the organization of which the current person is an
     * admin or owner. Other series are not revealed.
     */
    private DeskBookingSeries readAccessibleSeries(final UUID id) throws DataNotFoundException {
        final DeskBookingSeries series = deskBookingSeriesRepository.readById(id);
        final UUID personId = organizationAccess.requireCurrentPersonId();
        if (series.getPerson().getId().equals(personId)) {
            return series;
        }
        final UUID organizationId = series.getDesk().getFloorPlan().getOrganization().getId();
        if (!organizationAccess.isAdmin(organizationId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk booking series with given ID \"{0}\" found", id));
        }
        return series;
    }

    /**
     * Checks who may book the series and whether the series itself is valid.
     */
    private Request request(final UUID organizationId, final CreateDeskBookingSeriesDTO dto)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final UUID currentPersonId = organizationAccess.requireCurrentPersonId();
        final UUID personId = dto.getPersonId() == null ? currentPersonId : dto.getPersonId();
        final boolean onBehalf = !personId.equals(currentPersonId);
        final Desk desk = desksRepository.readById(dto.getDeskId());
        final FloorPlan floorPlan = desk.getFloorPlan();
        if (!floorPlan.getOrganization().getId().equals(organizationId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk with given ID \"{0}\" found", dto.getDeskId()));
        }
        OrganizationsServiceImpl.requireActive(floorPlan.getOrganization());
        if (onBehalf) {
            organizationAccess.requireAdmin(organizationId);
        }

        if (desk.getType() == DeskType.MEETING_ROOM) {
            throw new InvalidFloorPlanException(RoomBookingRules.ROOM_SERIES_NOT_SUPPORTED,
                    "Meeting rooms cannot be booked as a series.");
        }

        final DeskBookingSettings settings = deskBookingPolicies.settingsOf(organizationId);
        final LocalDate today = LocalDate.now();
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        if (!settings.isRecurringBookingsEnabled()) {
            errors.add(error(RECURRING_BOOKINGS_DISABLED, "frequency",
                    "Desks cannot be booked as a series in this organization.", null));
        }
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            errors.add(error(SERIES_END_BEFORE_START, "endDate",
                    "A series cannot end before it starts.", dto.getEndDate()));
        } else if (dto.getEndDate().isAfter(today.plusDays(settings.getSeriesHorizonDays()))) {
            errors.add(error(SERIES_OUTSIDE_HORIZON, "endDate", MessageFormat.format(
                    "A series can reach at most {0} days ahead.",
                    settings.getSeriesHorizonDays()), dto.getEndDate()));
        }
        if (dto.getFrequency() == DeskBookingFrequency.WEEKLY
                && (dto.getWeekdays() == null || dto.getWeekdays().isEmpty())) {
            errors.add(error(SERIES_WEEKDAYS_REQUIRED, "weekdays",
                    "A weekly series needs at least one weekday.", null));
        }
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
        if (!DeskAccess.mayBook(Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                personId)), floorPlan.getTeams().stream().map(Team::getId).toList(),
                desk.getTeams().stream().map(Team::getId).toList())) {
            throw new InvalidFloorPlanException(DeskAccess.DESK_RESTRICTED, MessageFormat.format(
                    "Desk \"{0}\" is reserved for other teams.", desk.getDeskNumber()));
        }
        return new Request(dto, organizationId, desk, floorPlan, currentPersonId, personId,
                onBehalf, settings, today);
    }

    /**
     * Every date of the series with the rules it violates. The series horizon replaces the
     * booking window, and the bookable dates before count as upcoming bookings.
     */
    private List<DeskBookingOccurrenceDTO> occurrences(final Request request) {
        final CreateDeskBookingSeriesDTO dto = request.dto();
        final List<LocalDate> dates = dto.recurrence().dates();
        if (dates.isEmpty()) {
            return List.of();
        }
        final LocalDate from = dates.getFirst();
        final LocalDate until = dates.getLast();
        final FloorPlan floorPlan = request.floorPlan();
        final DeskType type = request.desk().getType();
        final Map<LocalDate, List<DeskBookingSlot>> deskSlots = slotsByDate(
                deskBookingsRepository.findByDeskBetween(request.desk().getId(), from, until));
        final Map<LocalDate, List<DeskBookingSlot>> personSlots = slotsByDate(
                deskBookingsRepository.findByPersonBetween(request.personId(), from, until, type));
        final Integer capacity = DeskBookingPolicies.capacity(floorPlan, type);
        final Map<LocalDate, Map<DeskBookingSlot, Long>> planBookings = capacity == null
                ? Map.of()
                : deskBookingsRepository.countByFloorPlanPerDateAndSlot(floorPlan.getId(), from,
                        until, type);
        final List<DeskBookingRules.Closure> closures = deskBookingPolicies.closures(floorPlan,
                from, until);
        final Optional<Employment> employment = employmentsRepository
                .findByOrganizationAndPerson(request.organizationId(), request.personId());
        final long upcoming = deskBookingsRepository.countUpcoming(request.personId(),
                request.organizationId(), request.today(), type);

        final List<DeskBookingOccurrenceDTO> occurrences = new ArrayList<>();
        long bookable = 0;
        for (final LocalDate date : dates) {
            final DeskBookingRules.Context context = new DeskBookingRules.Context(
                    request.today(), request.settings().getSeriesHorizonDays(),
                    request.desk().isActive(),
                    employment.filter(value -> value.isActiveOn(date)).isPresent(),
                    deskSlots.getOrDefault(date, List.of()),
                    personSlots.getOrDefault(date, List.of()),
                    new DeskBookingRules.Policy(floorPlan.getBookableWeekdays(), closures,
                            capacity, planBookings.getOrDefault(date, Map.of()),
                            DeskBookingPolicies.maxUpcomingBookings(request.settings(), type),
                            upcoming + bookable),
                    request.onBehalf());
            final List<APIErrorDetailDTO> violations = DeskBookingRules.violations(date,
                    dto.getSlot(), context);
            if (violations.isEmpty()) {
                bookable++;
            }
            occurrences.add(new DeskBookingOccurrenceDTO(date, violations));
        }
        return occurrences;
    }

    private static Map<LocalDate, List<DeskBookingSlot>> slotsByDate(
            final List<DeskBooking> bookings) {
        return bookings.stream().collect(Collectors.groupingBy(DeskBooking::getBookingDate,
                Collectors.mapping(DeskBooking::getSlot, Collectors.toList())));
    }

    private DeskBookingSeriesDTO toDTO(final DeskBookingSeries series,
            final List<DeskBooking> occurrences) {
        final Desk desk = series.getDesk();
        final DeskBookingSeriesDTO dto = new DeskBookingSeriesDTO();
        dto.setId(series.getId());
        dto.setCreated(series.getCreated());
        dto.setUpdated(series.getUpdated());
        dto.setOrganizationId(desk.getFloorPlan().getOrganization().getId());
        dto.setFloorPlanId(desk.getFloorPlan().getId());
        dto.setFloorPlanName(desk.getFloorPlan().getName());
        dto.setDeskId(desk.getId());
        dto.setDeskNumber(desk.getDeskNumber());
        dto.setDeskType(desk.getType());
        dto.setSlot(series.getSlot());
        dto.setStartDate(series.getStartDate());
        dto.setEndDate(series.getEndDate());
        dto.setFrequency(series.getFrequency());
        dto.setInterval(series.getInterval());
        dto.setWeekdays(series.getWeekdays());
        dto.setPerson(deskBookingMapper.toPersonDTO(series.getPerson()));
        dto.setCreatedBy(deskBookingMapper.toPersonDTO(series.getCreatedBy()));
        dto.setSequence(series.getSequence());
        dto.setOccurrences(occurrences.stream().map(deskBookingMapper::toDTO).toList());
        return dto;
    }

    private static APIErrorDetailDTO error(final String errorCode, final String source,
            final String detail, final Object value) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source(source)
                .detail(detail)
                .value(value)
                .build();
    }
}
