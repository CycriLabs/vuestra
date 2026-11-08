package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FreeDesksService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDesksRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingSettingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlanClosuresRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.PropertyDefinitionsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.TeamsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.properties.ext.control.PropertyDefinitions;
import com.cycrilabs.vuestra.properties.ext.control.PropertyFilters;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidFloorPlanException.class })
public class FreeDesksServiceImpl implements FreeDesksService {
    private final OrganizationAccess organizationAccess;
    private final FloorPlansRepository floorPlansRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final FloorPlanClosuresRepository floorPlanClosuresRepository;
    private final DeskBookingSettingsRepository deskBookingSettingsRepository;
    private final PropertyDefinitionsRepository propertyDefinitionsRepository;
    private final TeamsRepository teamsRepository;
    private final DeskBookingConfig deskBookingConfig;

    /**
     * A free desk with the position of its floor in the layout, for sorting.
     */
    private record Result(FreeDeskDTO desk, int floorIndex) {
    }

    @Override
    public List<FreeDeskDTO> search(final UUID organizationId, final FreeDesksRequestDTO request)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final UUID currentPersonId = organizationAccess.requireCurrentPersonId();
        final UUID personId = request.getPersonId() == null ? currentPersonId
                : request.getPersonId();
        final boolean onBehalf = !personId.equals(currentPersonId);
        if (onBehalf) {
            organizationAccess.requireAdmin(organizationId);
        }
        validateDate(organizationId, request.getDate(), onBehalf);
        final PropertyFilters filters = PropertyFilters.parse(PropertyDefinitions.toDTOs(
                        propertyDefinitionsRepository.findByOrganization(organizationId,
                                request.getType().propertyEntityType())),
                request.getPropertyFilters() == null ? Map.of() : request.getPropertyFilters());
        if (!filters.errors().isEmpty()) {
            throw new InvalidFloorPlanException(filters.errors());
        }

        final LocalDate date = request.getDate();
        final DeskType type = request.getType();
        final boolean rooms = type == DeskType.MEETING_ROOM;
        final RoomBookingRules.Range range = rooms ? range(request) : null;
        final DeskBookingSlot slot = rooms ? RoomBookingRules.slotOf(range) : slot(request);
        final Set<UUID> teams = Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                personId));
        final List<FloorPlan> floorPlans = floorPlansRepository.findByOrganizationId(
                organizationId).stream()
                .filter(floorPlan -> floorPlan.getBookableWeekdays().contains(
                        date.getDayOfWeek()))
                .toList();
        final Set<UUID> closed = floorPlanClosuresRepository.findOverlapping(
                        floorPlans.stream().map(FloorPlan::getId).toList(), date, date).stream()
                .map(FloorPlanClosure::getFloorPlan)
                .map(FloorPlan::getId)
                .collect(Collectors.toSet());

        final List<Result> results = new ArrayList<>();
        for (final FloorPlan floorPlan : floorPlans) {
            if (closed.contains(floorPlan.getId())) {
                continue;
            }
            if (rooms && (range.start().isBefore(floorPlan.getOpensAt())
                    || range.end().isAfter(floorPlan.getClosesAt()))) {
                continue;
            }
            final List<DeskBooking> bookings = deskBookingsRepository.findByFloorPlanAndDate(
                    floorPlan.getId(), date);
            if (!hasRoom(floorPlan, type, slot, bookings)) {
                continue;
            }
            final Set<UUID> taken = bookings.stream()
                    .filter(booking -> rooms ? booking.getStartTime() != null
                            && range.overlaps(new RoomBookingRules.Range(booking.getStartTime(),
                                    booking.getEndTime()))
                            : booking.getSlot().overlaps(slot))
                    .map(booking -> booking.getDesk().getId())
                    .collect(Collectors.toSet());
            final List<UUID> floorPlanTeams = floorPlan.getTeams().stream().map(Team::getId)
                    .toList();
            final List<FloorDTO> floors = FloorPlanLayouts.floors(floorPlan.getLayout());
            final Map<String, Integer> floorIndex = new HashMap<>();
            for (int i = 0; i < floors.size(); i++) {
                floorIndex.put(floors.get(i).id(), i);
            }
            for (final Desk desk : floorPlan.getDesks()) {
                if (desk.getType() == type && desk.isActive() && !taken.contains(desk.getId())
                        && (!rooms || fits(desk, request.getMinCapacity()))
                        && DeskAccess.mayBook(teams, floorPlanTeams,
                                desk.getTeams().stream().map(Team::getId).toList())
                        && filters.matches(desk.getProperties())) {
                    final int index = floorIndex.getOrDefault(desk.getFloorId(), floors.size());
                    results.add(new Result(new FreeDeskDTO(floorPlan.getId(), floorPlan.getName(),
                            floorPlan.getBuilding(), desk.getFloorId(),
                            index < floors.size() ? floors.get(index).name() : null,
                            desk.getId(), desk.getMarkerId(), desk.getDeskNumber(),
                            desk.getType(), desk.getCapacity(), desk.getDescription(),
                            desk.getProperties()), index));
                }
            }
        }
        return results.stream()
                .sorted(Comparator
                        .comparing((Result result) -> result.desk().floorPlanName()
                                .toLowerCase(Locale.ROOT))
                        .thenComparing(result -> result.desk().floorPlanId())
                        .thenComparingInt(Result::floorIndex)
                        .thenComparing(result -> result.desk().number()))
                .map(Result::desk)
                .toList();
    }

    /**
     * The slot desks and parking spaces are searched for.
     */
    private static DeskBookingSlot slot(final FreeDesksRequestDTO request) {
        if (request.getSlot() == null) {
            throw new InvalidFloorPlanException(RoomBookingRules.DESK_BOOKING_SLOT_REQUIRED,
                    "Desks and parking spaces are searched for a slot.");
        }
        return request.getSlot();
    }

    /**
     * The time range meeting rooms are searched for.
     */
    private static RoomBookingRules.Range range(final FreeDesksRequestDTO request) {
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new InvalidFloorPlanException(RoomBookingRules.ROOM_TIME_REQUIRED,
                    "Meeting rooms are searched for a time range.");
        }
        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new InvalidFloorPlanException(RoomBookingRules.ROOM_TIME_INVALID,
                    "The time range has to start before it ends.");
        }
        return new RoomBookingRules.Range(request.getStartTime(), request.getEndTime());
    }

    /**
     * Whether the room has at least the seats.
     */
    private static boolean fits(final Desk room, final Integer minCapacity) {
        return minCapacity == null || room.getCapacity() != null
                && room.getCapacity().intValue() >= minCapacity.intValue();
    }

    /**
     * Rejects dates in the past and, for the own search, beyond the booking window, like
     * {@link DeskBookingRules#validateBooking}.
     */
    private void validateDate(final UUID organizationId, final LocalDate date,
            final boolean onBehalf) {
        final LocalDate today = LocalDate.now();
        final int windowDays = deskBookingSettingsRepository.findByOrganizationId(organizationId)
                .map(DeskBookingSettings::getWindowDays)
                .orElseGet(deskBookingConfig::windowDays);
        if (date.isBefore(today)) {
            throw new InvalidFloorPlanException(List.of(error(DeskBookingRules.DATE_IN_PAST,
                    "Desks cannot be booked in the past.", date)));
        }
        if (!onBehalf && date.isAfter(today.plusDays(windowDays))) {
            throw new InvalidFloorPlanException(List.of(error(
                    DeskBookingRules.OUTSIDE_BOOKING_WINDOW, MessageFormat.format(
                            "Desks can be booked at most {0} days ahead.", windowDays), date)));
        }
    }

    /**
     * Whether the capacity cap of the floor plan leaves room for one more booking of a desk of
     * the type for the slot.
     */
    private static boolean hasRoom(final FloorPlan floorPlan, final DeskType type,
            final DeskBookingSlot slot, final List<DeskBooking> bookings) {
        final Integer capacity = DeskBookingPolicies.capacity(floorPlan, type);
        if (capacity == null) {
            return true;
        }
        return DeskBookingCapacity.hasRoom(slot, capacity.intValue(), bookings.stream()
                .filter(booking -> booking.getDesk().getType() == type)
                .collect(Collectors.groupingBy(DeskBooking::getSlot, Collectors.counting())));
    }

    private static APIErrorDetailDTO error(final String errorCode, final String detail,
            final LocalDate date) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source("date")
                .detail(detail)
                .value(date)
                .build();
    }
}
