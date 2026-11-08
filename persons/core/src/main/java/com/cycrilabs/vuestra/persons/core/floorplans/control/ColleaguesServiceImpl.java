package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.ColleaguesService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FreeDesksService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.ColleagueOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDesksRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FavouriteColleaguesRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlanClosuresRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FavouriteColleague;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.TeamsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidFloorPlanException.class })
public class ColleaguesServiceImpl implements ColleaguesService {
    /**
     * Who is in the office: people with a desk or a parking space; meeting rooms don't count.
     */
    private static final List<DeskType> PRESENCE_TYPES = List.of(DeskType.DESK,
            DeskType.PARKING_SPACE);

    public static final String COLLEAGUE_SELF = "COLLEAGUE_SELF";

    private final FavouriteColleaguesRepository favouriteColleaguesRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final FloorPlansRepository floorPlansRepository;
    private final FloorPlanClosuresRepository floorPlanClosuresRepository;
    private final EmploymentsRepository employmentsRepository;
    private final TeamsRepository teamsRepository;
    private final PersonsRepository personsRepository;
    private final OrganizationAccess organizationAccess;
    private final DeskBookingPolicies deskBookingPolicies;
    private final DeskBookingMapper deskBookingMapper;
    private final FreeDesksService freeDesksService;

    // Favourites
    @Override
    public List<FavouriteColleagueDTO> readFavourites() {
        final UUID personId = organizationAccess.requireCurrentPersonId();
        final LocalDate today = LocalDate.now();
        final Map<UUID, String> organizations = organizationsOf(personId, today);
        return favouriteColleaguesRepository.findByPerson(personId).stream()
                .map(favourite -> toDTO(favourite.getColleague(), organizations, today))
                .toList();
    }

    @Override
    public FavouriteColleagueDTO addFavourite(final UUID colleagueId)
            throws DataNotFoundException {
        final UUID personId = organizationAccess.requireCurrentPersonId();
        if (personId.equals(colleagueId)) {
            throw new InvalidFloorPlanException(List.of(APIErrorDetailDTO.builder()
                    .errorCode(COLLEAGUE_SELF)
                    .source("colleagueId")
                    .detail("Persons cannot mark themselves as favourite colleague.")
                    .value(colleagueId)
                    .build()));
        }
        final LocalDate today = LocalDate.now();
        final Map<UUID, String> organizations = organizationsOf(personId, today);
        final Map<UUID, String> shared = sharedOrganizations(organizations, colleagueId, today);
        if (shared.isEmpty()) {
            throw new DataNotFoundException(
                    "No colleague with given ID \"" + colleagueId + "\" found");
        }
        final Person colleague = personsRepository.readById(colleagueId);
        if (favouriteColleaguesRepository.find(personId, colleagueId).isEmpty()) {
            final FavouriteColleague favourite = new FavouriteColleague();
            favourite.setPerson(personsRepository.readById(personId));
            favourite.setColleague(colleague);
            favouriteColleaguesRepository.persist(favourite);
        }
        return toDTO(colleague, organizations, today);
    }

    @Override
    public void removeFavourite(final UUID colleagueId) {
        favouriteColleaguesRepository.find(organizationAccess.requireCurrentPersonId(),
                colleagueId).ifPresent(favouriteColleaguesRepository::delete);
    }

    /**
     * The colleague with the organizations both belong to and the next booking in those of them
     * that show booker names.
     */
    private FavouriteColleagueDTO toDTO(final Person colleague,
            final Map<UUID, String> organizations, final LocalDate today) {
        final Map<UUID, String> shared = sharedOrganizations(organizations, colleague.getId(),
                today);
        final Set<UUID> visible = shared.keySet().stream()
                .filter(organizationId -> DeskBookingPrivacy.showsBookerNames(
                        deskBookingPolicies.settingsOf(organizationId),
                        organizationAccess.isAdmin(organizationId)))
                .collect(Collectors.toSet());
        final DeskBookingDTO nextBooking = visible.isEmpty() ? null
                : deskBookingsRepository.findByPersonFrom(colleague.getId(), today).stream()
                        .filter(booking -> booking.getDesk().getType() == DeskType.DESK
                                && visible.contains(booking.getDesk().getFloorPlan()
                                        .getOrganization().getId()))
                        .min(Comparator.comparing(DeskBooking::getBookingDate)
                                .thenComparing(DeskBooking::getSlot))
                        .map(deskBookingMapper::toDTO)
                        .orElse(null);
        return new FavouriteColleagueDTO(colleague.getId(), colleague.getFirstName(),
                colleague.getLastName(), shared.entrySet().stream()
                        .map(entry -> new ColleagueOrganizationDTO(entry.getKey(),
                                entry.getValue()))
                        .toList(),
                nextBooking);
    }

    /**
     * The organizations the person is employed in from the date on, by ID with their name, in
     * name order.
     */
    private Map<UUID, String> organizationsOf(final UUID personId, final LocalDate date) {
        final Map<UUID, String> organizations = new LinkedHashMap<>();
        for (final Employment employment : employmentsRepository.findActiveByPerson(personId,
                null, date)) {
            organizations.put(employment.getOrganization().getId(),
                    employment.getOrganization().getFirstName());
        }
        return organizations;
    }

    private Map<UUID, String> sharedOrganizations(final Map<UUID, String> organizations,
            final UUID colleagueId, final LocalDate date) {
        final Set<UUID> colleagueOrganizations = organizationsOf(colleagueId, date).keySet();
        final Map<UUID, String> shared = new LinkedHashMap<>(organizations);
        shared.keySet().retainAll(colleagueOrganizations);
        return shared;
    }

    // Office presence
    @Override
    public OfficePresenceDTO readOfficePresence(final UUID organizationId, final LocalDate date)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final UUID personId = organizationAccess.requireCurrentPersonId();
        final boolean admin = organizationAccess.isAdmin(organizationId);
        final boolean namesVisible = DeskBookingPrivacy.showsBookerNames(
                deskBookingPolicies.settingsOf(organizationId), admin);
        final Set<UUID> favourites = namesVisible
                ? favouriteColleaguesRepository.findColleagueIds(personId) : Set.of();
        final Set<UUID> teams = Set.copyOf(teamsRepository.findTeamIdsOfPerson(organizationId,
                personId));
        final List<FloorPlan> floorPlans = floorPlansRepository.findByOrganizationId(
                        organizationId).stream()
                .filter(floorPlan -> admin || DeskAccess.maySee(teams,
                        floorPlan.getTeams().stream().map(Team::getId).toList(),
                        floorPlan.isHiddenFromOthers()))
                .sorted(Comparator.comparing((FloorPlan floorPlan) ->
                        floorPlan.getName().toLowerCase(Locale.ROOT)))
                .toList();
        final Set<UUID> closed = floorPlanClosuresRepository.findOverlapping(
                        floorPlans.stream().map(FloorPlan::getId).toList(), date, date).stream()
                .map(FloorPlanClosure::getFloorPlan)
                .map(FloorPlan::getId)
                .collect(Collectors.toSet());
        final Map<UUID, List<DeskBooking>> bookingsByFloorPlan = deskBookingsRepository
                .findByOrganizationAndDate(organizationId, date, PRESENCE_TYPES).stream()
                .collect(Collectors.groupingBy(booking -> booking.getDesk().getFloorPlan()
                        .getId()));

        final List<OfficePresenceFloorPlanDTO> result = new ArrayList<>();
        for (final FloorPlan floorPlan : floorPlans) {
            final List<DeskBooking> bookings = bookingsByFloorPlan.getOrDefault(
                    floorPlan.getId(), List.of());
            final List<DeskBooking> deskBookings = bookings.stream()
                    .filter(booking -> booking.getDesk().getType() == DeskType.DESK)
                    .toList();
            final Map<String, String> floorNames = FloorPlanLayouts.floors(floorPlan.getLayout())
                    .stream()
                    .filter(floor -> floor.name() != null)
                    .collect(Collectors.toMap(FloorDTO::id, FloorDTO::name, (a, b) -> a));
            result.add(new OfficePresenceFloorPlanDTO(floorPlan.getId(), floorPlan.getName(),
                    floorPlan.getBuilding(),
                    DeskBookingPolicies.activeDesks(floorPlan, DeskType.DESK),
                    closed.contains(floorPlan.getId())
                            || !floorPlan.getBookableWeekdays().contains(date.getDayOfWeek()),
                    deskBookings.stream().filter(booking -> booking.getSlot()
                            .overlaps(DeskBookingSlot.MORNING)).count(),
                    deskBookings.stream().filter(booking -> booking.getSlot()
                            .overlaps(DeskBookingSlot.AFTERNOON)).count(),
                    bookings.stream()
                            .filter(booking -> DeskBookingPrivacy.showsBooker(namesVisible,
                                    booking.getPerson().getId().equals(personId)))
                            .map(booking -> toPresenceDTO(booking, personId, favourites,
                                    floorNames))
                            .sorted(Comparator
                                    .comparing((OfficePresenceBookingDTO booking) ->
                                            !booking.favourite())
                                    .thenComparing(booking -> booking.person().lastName(),
                                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                                    .thenComparing(booking -> booking.person().firstName(),
                                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                                    .thenComparing(OfficePresenceBookingDTO::deskType)
                                    .thenComparing(OfficePresenceBookingDTO::slot))
                            .toList()));
        }
        return new OfficePresenceDTO(date, namesVisible, result);
    }

    private OfficePresenceBookingDTO toPresenceDTO(final DeskBooking booking,
            final UUID personId, final Set<UUID> favourites,
            final Map<String, String> floorNames) {
        final Desk desk = booking.getDesk();
        final UUID bookerId = booking.getPerson().getId();
        return new OfficePresenceBookingDTO(booking.getId(), desk.getId(), desk.getDeskNumber(),
                desk.getType(), desk.getFloorId(), floorNames.get(desk.getFloorId()),
                booking.getSlot(), deskBookingMapper.toPersonDTO(booking.getPerson()), favourites.contains(bookerId),
                bookerId.equals(personId));
    }

    // Desk suggestions
    @Override
    public List<DeskSuggestionDTO> suggestDesks(final UUID organizationId, final LocalDate date,
            final DeskBookingSlot slot) throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final UUID personId = organizationAccess.requireCurrentPersonId();
        if (!DeskBookingPrivacy.showsBookerNames(deskBookingPolicies.settingsOf(organizationId),
                organizationAccess.isAdmin(organizationId))) {
            return List.of();
        }
        final Set<UUID> favourites = favouriteColleaguesRepository.findColleagueIds(personId);
        if (favourites.isEmpty()) {
            return List.of();
        }
        final List<DeskBooking> colleagueBookings = deskBookingsRepository
                .findByOrganizationAndDate(organizationId, date, List.of(DeskType.DESK)).stream()
                .filter(booking -> favourites.contains(booking.getPerson().getId())
                        && booking.getSlot().overlaps(slot))
                .toList();
        if (colleagueBookings.isEmpty()) {
            return List.of();
        }
        final FreeDesksRequestDTO request = new FreeDesksRequestDTO();
        request.setDate(date);
        request.setSlot(slot);
        final Map<UUID, Map<String, DeskSuggestions.Position>> positions = new HashMap<>();
        final List<DeskSuggestions.Seat> seats = new ArrayList<>();
        for (final DeskBooking booking : colleagueBookings) {
            final Desk desk = booking.getDesk();
            final FloorPlan floorPlan = desk.getFloorPlan();
            positions.computeIfAbsent(floorPlan.getId(),
                    id -> FloorPlanLayouts.markerPositions(floorPlan.getLayout()));
            seats.add(new DeskSuggestions.Seat(floorPlan.getId(), desk.getFloorId(),
                    desk.getMarkerId(), desk.getDeskNumber(),
                    deskBookingMapper.toPersonDTO(booking.getPerson())));
        }
        return DeskSuggestions.nearest(freeDesksService.search(organizationId, request), seats,
                positions, DeskSuggestions.LIMIT);
    }
}
