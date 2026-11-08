package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingAnalyticsService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDayDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportEntryDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportPersonDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlanClosuresRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingCount;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidFloorPlanException.class })
public class DeskBookingAnalyticsServiceImpl implements DeskBookingAnalyticsService {
    public static final String ANALYTICS_RANGE_INVALID = "ANALYTICS_RANGE_INVALID";
    public static final String PRESENCE_REPORT_DISABLED = "PRESENCE_REPORT_DISABLED";

    private final OrganizationAccess organizationAccess;
    private final FloorPlansRepository floorPlansRepository;
    private final FloorPlanClosuresRepository floorPlanClosuresRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final DeskBookingPolicies deskBookingPolicies;
    private final DeskBookingMapper deskBookingMapper;

    @Override
    public OccupancyDTO readOccupancy(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId, final DeskType type)
            throws DataNotFoundException {
        organizationAccess.requireAdmin(organizationId);
        validateRange(from, to, MAX_OCCUPANCY_DAYS);
        final List<FloorPlan> floorPlans = floorPlans(organizationId, floorPlanId);
        final Map<UUID, List<DeskOccupancy.Closure>> closures = floorPlanClosuresRepository
                .findOverlapping(floorPlans.stream().map(FloorPlan::getId).toList(), from, to)
                .stream()
                .collect(Collectors.groupingBy(closure -> closure.getFloorPlan().getId(),
                        Collectors.mapping(DeskBookingAnalyticsServiceImpl::toClosure,
                                Collectors.toList())));
        final boolean rooms = type == DeskType.MEETING_ROOM;
        final List<DeskOccupancy.Plan> plans = floorPlans.stream()
                .map(floorPlan -> new DeskOccupancy.Plan(floorPlan.getId(), floorPlan.getName(),
                        DeskBookingPolicies.activeDesks(floorPlan, type),
                        rooms ? (int) DeskOccupancy.quarterHours(floorPlan.getOpensAt(),
                                floorPlan.getClosesAt()) : DeskOccupancy.slots(
                                DeskBookingSlot.FULL_DAY),
                        floorPlan.getBookableWeekdays(),
                        closures.getOrDefault(floorPlan.getId(), List.of())))
                .toList();
        final List<OccupancyDayDTO> days = rooms
                ? DeskOccupancy.days(plans, bookedQuarterHours(organizationId, from, to,
                        floorPlanId), from, to)
                : DeskOccupancy.days(plans, deskBookingsRepository.countByOrganizationPerDay(
                        organizationId, from, to, floorPlanId, type), from, to);

        final LocalDate today = LocalDate.now();
        final LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        final List<DeskBookingCount> week = deskBookingsRepository.countByOrganizationPerDay(
                organizationId, monday, monday.plusDays(6), floorPlanId, type);
        return new OccupancyDTO(from, to,
                week.stream().filter(count -> count.date().equals(today))
                        .mapToLong(DeskBookingCount::bookings).sum(),
                week.stream().mapToLong(DeskBookingCount::bookings).sum(),
                days, DeskOccupancy.weekdays(days));
    }

    @Override
    public PresenceReportDTO readPresenceReport(final UUID organizationId, final LocalDate from,
            final LocalDate to, final UUID floorPlanId, final DeskType type)
            throws DataNotFoundException {
        organizationAccess.requireAdmin(organizationId);
        if (!deskBookingPolicies.settingsOf(organizationId).isPresenceReportEnabled()) {
            throw new InvalidFloorPlanException(List.of(APIErrorDetailDTO.builder()
                    .errorCode(PRESENCE_REPORT_DISABLED)
                    .source("organizationId")
                    .detail("The organization turned the presence report off.")
                    .value(organizationId)
                    .build()));
        }
        validateRange(from, to, MAX_PRESENCE_DAYS);
        floorPlans(organizationId, floorPlanId);
        final Map<UUID, List<DeskBooking>> byPerson = deskBookingsRepository
                .findByOrganizationBetween(organizationId, from, to, floorPlanId, type).stream()
                .collect(Collectors.groupingBy(booking -> booking.getPerson().getId(),
                        LinkedHashMap::new, Collectors.toList()));
        return new PresenceReportDTO(from, to, byPerson.entrySet().stream()
                .map(entry -> new PresenceReportPersonDTO(
                        deskBookingMapper.toPersonDTO(entry.getValue().getFirst().getPerson()),
                        entry.getValue().stream()
                                .map(booking -> new PresenceReportEntryDTO(
                                        booking.getBookingDate(), booking.getSlot(),
                                        booking.getStartTime(), booking.getEndTime(),
                                        booking.getDesk().getFloorPlan().getName(),
                                        booking.getDesk().getDeskNumber()))
                                .toList()))
                .sorted(Comparator
                        .comparing((PresenceReportPersonDTO person) -> sortName(person.person()))
                        .thenComparing(person -> person.person().id()))
                .toList());
    }

    /**
     * Booked quarter hours of meeting rooms per floor plan and date.
     */
    private Map<UUID, Map<LocalDate, Long>> bookedQuarterHours(final UUID organizationId,
            final LocalDate from, final LocalDate to, final UUID floorPlanId) {
        final Map<UUID, Map<LocalDate, Long>> booked = new HashMap<>();
        for (final DeskBooking booking : deskBookingsRepository.findByOrganizationBetween(
                organizationId, from, to, floorPlanId, DeskType.MEETING_ROOM)) {
            if (booking.getStartTime() != null && booking.getEndTime() != null) {
                booked.computeIfAbsent(booking.getDesk().getFloorPlan().getId(),
                                id -> new HashMap<>())
                        .merge(booking.getBookingDate(), DeskOccupancy.quarterHours(
                                booking.getStartTime(), booking.getEndTime()), Long::sum);
            }
        }
        return booked;
    }

    /**
     * The floor plans of the organization by name, or the given one of them.
     */
    private List<FloorPlan> floorPlans(final UUID organizationId, final UUID floorPlanId)
            throws DataNotFoundException {
        final List<FloorPlan> floorPlans = floorPlansRepository.findByOrganizationId(
                        organizationId).stream()
                .filter(floorPlan -> floorPlanId == null || floorPlan.getId().equals(floorPlanId))
                .sorted(Comparator.comparing((FloorPlan floorPlan) ->
                        floorPlan.getName().toLowerCase(Locale.ROOT)))
                .toList();
        if (floorPlanId != null && floorPlans.isEmpty()) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No floor plan with given ID \"{0}\" found", floorPlanId));
        }
        return floorPlans;
    }

    static void validateRange(final LocalDate from, final LocalDate to, final int maxDays) {
        if (to.isBefore(from) || ChronoUnit.DAYS.between(from, to) + 1 > maxDays) {
            throw new InvalidFloorPlanException(List.of(APIErrorDetailDTO.builder()
                    .errorCode(ANALYTICS_RANGE_INVALID)
                    .source("to")
                    .detail(MessageFormat.format(
                            "The range has to start before it ends and span at most {0} days.",
                            maxDays))
                    .value(to)
                    .build()));
        }
    }

    private static DeskOccupancy.Closure toClosure(final FloorPlanClosure closure) {
        return new DeskOccupancy.Closure(closure.getFrom(), closure.getUntil());
    }

    private static String sortName(final BookingPersonDTO person) {
        return (Objects.toString(person.lastName(), "") + " "
                + Objects.toString(person.firstName(), "")).toLowerCase(Locale.ROOT);
    }
}
