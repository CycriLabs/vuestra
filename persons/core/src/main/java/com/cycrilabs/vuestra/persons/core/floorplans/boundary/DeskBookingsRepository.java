package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingCount;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking_;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk_;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan_;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsRepository {
    private static final char LIKE_ESCAPE = '\\';

    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(@NotNull final DeskBooking entity) throws DuplicateEntityKeyException {
        try {
            entity.setCreator(authenticatedUser.getCreator());
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.persist(entity);
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e instanceof ConstraintViolationException) {
                throw new DuplicateEntityKeyException(MessageFormat.format(
                        "Desk is already booked on \"{0}\" ({1}).",
                        entity.getBookingDate(), entity.getSlot()));
            }
            throw e;
        }
    }

    /**
     * Flushes the changes of the booking.
     *
     * @throws DuplicateEntityKeyException
     *         if the desk is already booked for the new date and slot
     */
    @Transactional
    public void update(@NotNull final DeskBooking entity) throws DuplicateEntityKeyException {
        try {
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e instanceof ConstraintViolationException) {
                throw new DuplicateEntityKeyException(MessageFormat.format(
                        "Desk is already booked on \"{0}\" ({1}).",
                        entity.getBookingDate(), entity.getSlot()));
            }
            throw e;
        }
    }

    public DeskBooking readById(@NotNull final UUID id) throws DataNotFoundException {
        final DeskBooking entity = entityManager.find(DeskBooking.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No desk booking with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    @Transactional
    public void delete(@NotNull final DeskBooking entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    public List<DeskBooking> findByFloorPlanAndDate(@NotNull final UUID floorPlanId,
            @NotNull final LocalDate date) {
        final TypedQuery<DeskBooking> query = entityManager.createNamedQuery(
                DeskBooking.FIND_BY_FLOOR_PLAN_AND_DATE, DeskBooking.class);
        query.setParameter("floorPlanId", floorPlanId);
        query.setParameter("bookingDate", date);
        return query.getResultList();
    }

    public List<DeskBooking> findByDeskAndDate(@NotNull final UUID deskId,
            @NotNull final LocalDate date) {
        final TypedQuery<DeskBooking> query = entityManager.createNamedQuery(
                DeskBooking.FIND_BY_DESK_AND_DATE, DeskBooking.class);
        query.setParameter("deskId", deskId);
        query.setParameter("bookingDate", date);
        return query.getResultList();
    }

    /**
     * The desks among the given ones that have bookings on or after the date.
     */
    public Set<UUID> findBookedDeskIds(@NotNull final Collection<UUID> deskIds,
            @NotNull final LocalDate from) {
        if (deskIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(entityManager.createQuery(
                        "SELECT DISTINCT db.desk.id FROM DeskBooking db "
                                + "WHERE db.desk.id IN :deskIds AND db.bookingDate >= :from",
                        UUID.class)
                .setParameter("deskIds", deskIds)
                .setParameter("from", from)
                .getResultList());
    }

    /**
     * Bookings of the person on the date of desks of the type, across organizations.
     */
    public List<DeskBooking> findByPersonAndDate(@NotNull final UUID personId,
            @NotNull final LocalDate date, @NotNull final DeskType type) {
        return entityManager.createNamedQuery(DeskBooking.FIND_BY_PERSON_AND_DATE,
                        DeskBooking.class)
                .setParameter("personId", personId)
                .setParameter("bookingDate", date)
                .setParameter("type", type)
                .getResultList();
    }

    /**
     * Bookings of the person, and meeting room bookings the person attends, matching the request,
     * with their desk and floor plan, one page in the order of
     * {@link #range(DeskBookingsRequestDTO, LocalDate)}.
     */
    public List<DeskBooking> findByPerson(@NotNull final UUID personId,
            @NotNull final DeskBookingsRequestDTO request, @NotNull final LocalDate today) {
        return find(new Owner(personId, null), request, today);
    }

    /**
     * Bookings of desks of the organization matching the request, like
     * {@link #findByPerson(UUID, DeskBookingsRequestDTO, LocalDate)}; the search also matches the
     * name of the booking person.
     */
    public List<DeskBooking> findByOrganization(@NotNull final UUID organizationId,
            @NotNull final DeskBookingsRequestDTO request, @NotNull final LocalDate today) {
        return find(new Owner(null, organizationId), request, today);
    }

    /**
     * Number of bookings of desks of the organization matching the request, regardless of
     * paging.
     */
    public long countByOrganization(@NotNull final UUID organizationId,
            @NotNull final DeskBookingsRequestDTO request, @NotNull final LocalDate today) {
        return count(new Owner(null, organizationId), request, today);
    }

    /**
     * Bookings of desks of the floor plan on or after the date, with their person, desk and
     * floor plan, ordered by date.
     */
    public List<DeskBooking> findByFloorPlanFrom(@NotNull final UUID floorPlanId,
            @NotNull final LocalDate from) {
        return entityManager.createQuery("SELECT db FROM DeskBooking db JOIN FETCH db.person "
                                + "JOIN FETCH db.createdBy JOIN FETCH db.desk d "
                                + "JOIN FETCH d.floorPlan fp WHERE fp.id = :floorPlanId "
                                + "AND db.bookingDate >= :from ORDER BY db.bookingDate",
                        DeskBooking.class)
                .setParameter("floorPlanId", floorPlanId)
                .setParameter("from", from)
                .getResultList();
    }

    private List<DeskBooking> find(final Owner owner, final DeskBookingsRequestDTO request,
            final LocalDate today) {
        final DateRange range = range(request, today);
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<DeskBooking> cq = cb.createQuery(DeskBooking.class);
        final Root<DeskBooking> root = cq.from(DeskBooking.class);
        root.fetch(DeskBooking_.person);
        root.fetch(DeskBooking_.createdBy);
        @SuppressWarnings("unchecked")
        final Join<DeskBooking, Desk> desk =
                (Join<DeskBooking, Desk>) root.fetch(DeskBooking_.desk);
        @SuppressWarnings("unchecked")
        final Join<Desk, FloorPlan> floorPlan =
                (Join<Desk, FloorPlan>) desk.fetch(Desk_.floorPlan);

        // slots are persisted by name; sort them in declaration order instead
        CriteriaBuilder.SimpleCase<DeskBookingSlot, Integer> slotCase =
                cb.selectCase(root.get(DeskBooking_.slot));
        for (final DeskBookingSlot slot : DeskBookingSlot.values()) {
            slotCase = slotCase.when(slot, Integer.valueOf(slot.ordinal()));
        }
        final Expression<Integer> slotOrder =
                slotCase.otherwise(Integer.valueOf(DeskBookingSlot.values().length));
        final List<Order> order = range.newestFirst()
                ? List.of(cb.desc(root.get(DeskBooking_.bookingDate)), cb.desc(slotOrder),
                        cb.desc(root.get(DeskBooking_.startTime)),
                        cb.desc(root.get(DeskBooking_.id)))
                : List.of(cb.asc(root.get(DeskBooking_.bookingDate)), cb.asc(slotOrder),
                        cb.asc(root.get(DeskBooking_.startTime)),
                        cb.asc(root.get(DeskBooking_.id)));
        cq.select(root)
                .where(createPredicates(cb, cq, root, desk, floorPlan, owner, request, range))
                .orderBy(order);

        final TypedQuery<DeskBooking> query = entityManager.createQuery(cq);
        query.setFirstResult(request.getSkip().intValue());
        if (request.getTop().intValue() > 0) {
            query.setMaxResults(request.getTop().intValue());
        }
        return query.getResultList();
    }

    /**
     * Number of bookings of the person matching the request, regardless of paging.
     */
    public long countByPerson(@NotNull final UUID personId,
            @NotNull final DeskBookingsRequestDTO request, @NotNull final LocalDate today) {
        return count(new Owner(personId, null), request, today);
    }

    private long count(final Owner owner, final DeskBookingsRequestDTO request,
            final LocalDate today) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<DeskBooking> root = cq.from(DeskBooking.class);
        final Join<DeskBooking, Desk> desk = root.join(DeskBooking_.desk);
        final Join<Desk, FloorPlan> floorPlan = desk.join(Desk_.floorPlan);
        cq.select(cb.count(root)).where(createPredicates(cb, cq, root, desk, floorPlan, owner,
                request, range(request, today)));
        return entityManager.createQuery(cq).getSingleResult().longValue();
    }

    /**
     * The date range and order selected by the request: {@code UPCOMING} narrows the range to
     * today and later, {@code COMPLETED} to the days before today and orders newest first.
     * Without status and range, the bookings of today and later are selected.
     */
    public static DateRange range(@NotNull final DeskBookingsRequestDTO request,
            @NotNull final LocalDate today) {
        final LocalDate from = request.getFrom();
        final LocalDate to = request.getTo();
        if (request.getStatus() == null) {
            return new DateRange(from == null && to == null ? today : from, to, false);
        }
        return switch (request.getStatus()) {
            case UPCOMING -> new DateRange(from == null || from.isBefore(today) ? today : from,
                    to, false);
            case COMPLETED -> {
                final LocalDate yesterday = today.minusDays(1);
                yield new DateRange(from, to == null || to.isAfter(yesterday) ? yesterday : to,
                        true);
            }
        };
    }

    private static Predicate[] createPredicates(final CriteriaBuilder cb,
            final AbstractQuery<?> query, final Root<DeskBooking> root,
            final Join<DeskBooking, Desk> desk, final Join<Desk, FloorPlan> floorPlan, final Owner owner,
            final DeskBookingsRequestDTO request, final DateRange range) {
        final List<Predicate> predicates = new ArrayList<>();
        if (owner.personId() != null) {
            // the own bookings and the meeting room bookings the person attends
            final Subquery<UUID> attended = query.subquery(UUID.class);
            final Root<DeskBooking> attendedRoot = attended.from(DeskBooking.class);
            final Join<DeskBooking, Person> attendee = attendedRoot.join(DeskBooking_.attendees);
            attended.select(attendedRoot.get(DeskBooking_.id))
                    .where(cb.equal(attendee.get(Person_.id), owner.personId()));
            predicates.add(cb.or(
                    cb.equal(root.get(DeskBooking_.person).get(Person_.id), owner.personId()),
                    root.get(DeskBooking_.id).in(attended)));
        }
        if (owner.organizationId() != null) {
            predicates.add(cb.equal(floorPlan.get(FloorPlan_.organization).get(Person_.id),
                    owner.organizationId()));
        }
        if (range.from() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get(DeskBooking_.bookingDate),
                    range.from()));
        }
        if (range.to() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get(DeskBooking_.bookingDate), range.to()));
        }
        if (request.getOrganizations() != null && !request.getOrganizations().isEmpty()) {
            predicates.add(floorPlan.get(FloorPlan_.organization).get(Person_.id)
                    .in(request.getOrganizations()));
        }
        if (request.getFloorPlans() != null && !request.getFloorPlans().isEmpty()) {
            predicates.add(floorPlan.get(FloorPlan_.id).in(request.getFloorPlans()));
        }
        if (request.getDesks() != null && !request.getDesks().isEmpty()) {
            predicates.add(desk.get(Desk_.id).in(request.getDesks()));
        }
        if (request.getPersons() != null && !request.getPersons().isEmpty()) {
            predicates.add(root.get(DeskBooking_.person).get(Person_.id)
                    .in(request.getPersons()));
        }
        if (request.getSlots() != null && !request.getSlots().isEmpty()) {
            predicates.add(root.get(DeskBooking_.slot).in(request.getSlots()));
        }
        if (request.getTypes() != null && !request.getTypes().isEmpty()) {
            predicates.add(desk.get(Desk_.type).in(request.getTypes()));
        }
        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            final String pattern =
                    "%" + escapeLike(request.getSearch().strip().toLowerCase()) + "%";
            final List<Predicate> matches = new ArrayList<>(List.of(
                    cb.like(cb.lower(desk.get(Desk_.deskNumber)), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(floorPlan.get(FloorPlan_.name)), pattern, LIKE_ESCAPE)));
            if (owner.personId() == null) {
                final Path<Person> person = root.get(DeskBooking_.person);
                matches.add(cb.like(cb.lower(person.get(Person_.firstName)), pattern,
                        LIKE_ESCAPE));
                matches.add(cb.like(cb.lower(person.get(Person_.lastName)), pattern,
                        LIKE_ESCAPE));
                matches.add(cb.like(cb.lower(cb.concat(cb.concat(person.get(Person_.firstName),
                        " "), person.get(Person_.lastName))), pattern, LIKE_ESCAPE));
            }
            predicates.add(cb.or(matches.toArray(Predicate[]::new)));
        }
        return predicates.toArray(Predicate[]::new);
    }

    private static String escapeLike(final String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /**
     * Number of bookings of desks of the type on the floor plan and date per slot; slots without
     * bookings are missing.
     */
    public Map<DeskBookingSlot, Long> countByFloorPlanAndDatePerSlot(
            @NotNull final UUID floorPlanId, @NotNull final LocalDate date,
            @NotNull final DeskType type) {
        final Map<DeskBookingSlot, Long> counts = new EnumMap<>(DeskBookingSlot.class);
        entityManager.createQuery("SELECT db.slot, COUNT(db) FROM DeskBooking db "
                                + "WHERE db.desk.floorPlan.id = :floorPlanId "
                                + "AND db.desk.type = :type "
                                + "AND db.bookingDate = :bookingDate GROUP BY db.slot",
                        Object[].class)
                .setParameter("floorPlanId", floorPlanId)
                .setParameter("type", type)
                .setParameter("bookingDate", date)
                .getResultList()
                .forEach(row -> counts.put((DeskBookingSlot) row[0], (Long) row[1]));
        return counts;
    }

    /**
     * Bookings of the desk from one date until another, both inclusive.
     */
    public List<DeskBooking> findByDeskBetween(@NotNull final UUID deskId,
            @NotNull final LocalDate from, @NotNull final LocalDate until) {
        return entityManager.createQuery("SELECT db FROM DeskBooking db "
                                + "WHERE db.desk.id = :deskId "
                                + "AND db.bookingDate BETWEEN :from AND :until",
                        DeskBooking.class)
                .setParameter("deskId", deskId)
                .setParameter("from", from)
                .setParameter("until", until)
                .getResultList();
    }

    /**
     * Bookings of desks of the type by the person from one date until another, both inclusive,
     * across organizations.
     */
    public List<DeskBooking> findByPersonBetween(@NotNull final UUID personId,
            @NotNull final LocalDate from, @NotNull final LocalDate until,
            @NotNull final DeskType type) {
        return entityManager.createQuery("SELECT db FROM DeskBooking db "
                                + "WHERE db.person.id = :personId AND db.desk.type = :type "
                                + "AND db.bookingDate BETWEEN :from AND :until",
                        DeskBooking.class)
                .setParameter("personId", personId)
                .setParameter("type", type)
                .setParameter("from", from)
                .setParameter("until", until)
                .getResultList();
    }

    /**
     * Number of bookings of desks of the type on the floor plan per date and slot from one date
     * until another, both inclusive; dates and slots without bookings are missing.
     */
    public Map<LocalDate, Map<DeskBookingSlot, Long>> countByFloorPlanPerDateAndSlot(
            @NotNull final UUID floorPlanId, @NotNull final LocalDate from,
            @NotNull final LocalDate until, @NotNull final DeskType type) {
        final Map<LocalDate, Map<DeskBookingSlot, Long>> counts = new HashMap<>();
        entityManager.createQuery("SELECT db.bookingDate, db.slot, COUNT(db) FROM DeskBooking db "
                                + "WHERE db.desk.floorPlan.id = :floorPlanId "
                                + "AND db.desk.type = :type "
                                + "AND db.bookingDate BETWEEN :from AND :until "
                                + "GROUP BY db.bookingDate, db.slot",
                        Object[].class)
                .setParameter("floorPlanId", floorPlanId)
                .setParameter("type", type)
                .setParameter("from", from)
                .setParameter("until", until)
                .getResultList()
                .forEach(row -> counts.computeIfAbsent((LocalDate) row[0],
                                date -> new EnumMap<>(DeskBookingSlot.class))
                        .put((DeskBookingSlot) row[1], (Long) row[2]));
        return counts;
    }

    /**
     * Occurrences of the series, with their person, desk and floor plan, ordered by date;
     * from the date on if given.
     */
    public List<DeskBooking> findBySeries(@NotNull final UUID seriesId, final LocalDate from) {
        final TypedQuery<DeskBooking> query = entityManager.createQuery(
                "SELECT db FROM DeskBooking db JOIN FETCH db.person JOIN FETCH db.createdBy "
                        + "JOIN FETCH db.desk d JOIN FETCH d.floorPlan fp "
                        + "WHERE db.series.id = :seriesId"
                        + (from == null ? "" : " AND db.bookingDate >= :from")
                        + " ORDER BY db.bookingDate", DeskBooking.class);
        query.setParameter("seriesId", seriesId);
        if (from != null) {
            query.setParameter("from", from);
        }
        return query.getResultList();
    }

    /**
     * Number of bookings of desks of the type of the organization per date, floor plan and slot
     * in the range (inclusive), optionally of one floor plan only.
     */
    public List<DeskBookingCount> countByOrganizationPerDay(
            @NotNull final UUID organizationId, @NotNull final LocalDate from,
            @NotNull final LocalDate to, final UUID floorPlanId, @NotNull final DeskType type) {
        final TypedQuery<Object[]> query = entityManager.createQuery(
                "SELECT db.bookingDate, fp.id, db.slot, COUNT(db) FROM DeskBooking db "
                        + "JOIN db.desk d JOIN d.floorPlan fp "
                        + "WHERE fp.organization.id = :organizationId AND d.type = :type "
                        + "AND db.bookingDate BETWEEN :from AND :to"
                        + (floorPlanId == null ? "" : " AND fp.id = :floorPlanId")
                        + " GROUP BY db.bookingDate, fp.id, db.slot", Object[].class)
                .setParameter("organizationId", organizationId)
                .setParameter("type", type)
                .setParameter("from", from)
                .setParameter("to", to);
        if (floorPlanId != null) {
            query.setParameter("floorPlanId", floorPlanId);
        }
        return query.getResultStream()
                .map(row -> new DeskBookingCount((LocalDate) row[0], (UUID) row[1],
                        (DeskBookingSlot) row[2], ((Number) row[3]).longValue()))
                .toList();
    }

    /**
     * Bookings of desks of the type of the organization in the range (inclusive), optionally of
     * one floor plan only, with their person, desk and floor plan.
     */
    public List<DeskBooking> findByOrganizationBetween(@NotNull final UUID organizationId,
            @NotNull final LocalDate from, @NotNull final LocalDate to, final UUID floorPlanId,
            @NotNull final DeskType type) {
        final TypedQuery<DeskBooking> query = entityManager.createQuery(
                "SELECT db FROM DeskBooking db JOIN FETCH db.person JOIN FETCH db.desk d "
                        + "JOIN FETCH d.floorPlan fp WHERE fp.organization.id = :organizationId "
                        + "AND d.type = :type AND db.bookingDate BETWEEN :from AND :to"
                        + (floorPlanId == null ? "" : " AND fp.id = :floorPlanId")
                        + " ORDER BY db.bookingDate, db.slot", DeskBooking.class)
                .setParameter("organizationId", organizationId)
                .setParameter("type", type)
                .setParameter("from", from)
                .setParameter("to", to);
        if (floorPlanId != null) {
            query.setParameter("floorPlanId", floorPlanId);
        }
        return query.getResultList();
    }

    /**
     * Bookings of desks of the types of the organization on the date, with their person, desk
     * and floor plan.
     */
    public List<DeskBooking> findByOrganizationAndDate(@NotNull final UUID organizationId,
            @NotNull final LocalDate date, @NotNull final Collection<DeskType> types) {
        return entityManager.createQuery("SELECT db FROM DeskBooking db JOIN FETCH db.person "
                                + "JOIN FETCH db.desk d JOIN FETCH d.floorPlan fp "
                                + "WHERE fp.organization.id = :organizationId "
                                + "AND d.type IN :types AND db.bookingDate = :date",
                        DeskBooking.class)
                .setParameter("organizationId", organizationId)
                .setParameter("types", types)
                .setParameter("date", date)
                .getResultList();
    }

    /**
     * Bookings of the person on or after the date across organizations, with their desk and
     * floor plan, ordered by date.
     */
    public List<DeskBooking> findByPersonFrom(@NotNull final UUID personId,
            @NotNull final LocalDate from) {
        return entityManager.createQuery("SELECT db FROM DeskBooking db JOIN FETCH db.person "
                                + "JOIN FETCH db.createdBy JOIN FETCH db.desk d "
                                + "JOIN FETCH d.floorPlan fp WHERE db.person.id = :personId "
                                + "AND db.bookingDate >= :from ORDER BY db.bookingDate",
                        DeskBooking.class)
                .setParameter("personId", personId)
                .setParameter("from", from)
                .getResultList();
    }

    /**
     * Meeting room bookings the person attends on or after the date, with their person, desk and
     * floor plan, ordered by date.
     */
    public List<DeskBooking> findAttendedFrom(@NotNull final UUID personId,
            @NotNull final LocalDate from) {
        return entityManager.createQuery("SELECT DISTINCT db FROM DeskBooking db "
                                + "JOIN FETCH db.person JOIN FETCH db.createdBy "
                                + "JOIN FETCH db.desk d JOIN FETCH d.floorPlan fp "
                                + "JOIN db.attendees a WHERE a.id = :personId "
                                + "AND db.bookingDate >= :from ORDER BY db.bookingDate",
                        DeskBooking.class)
                .setParameter("personId", personId)
                .setParameter("from", from)
                .getResultList();
    }

    /**
     * Locks the bookings on the date without a claimed reminder until the end of the
     * transaction; bookings locked by others are skipped.
     */
    public List<DeskBooking> lockUnreminded(@NotNull final LocalDate date) {
        @SuppressWarnings("unchecked")
        final List<DeskBooking> bookings = entityManager.createNativeQuery("""
                        SELECT * FROM {h-schema}desk_booking
                        WHERE booking_date = :date AND reminded_at IS NULL
                        FOR UPDATE SKIP LOCKED""", DeskBooking.class)
                .setParameter("date", date)
                .getResultList();
        return bookings;
    }

    @Transactional
    public void flush() {
        entityManager.flush();
    }

    /**
     * Number of bookings of desks of the type by the person in the organization on or after the
     * date.
     */
    public long countUpcoming(@NotNull final UUID personId, @NotNull final UUID organizationId,
            @NotNull final LocalDate from, @NotNull final DeskType type) {
        return entityManager.createQuery("SELECT COUNT(db) FROM DeskBooking db "
                                + "WHERE db.person.id = :personId "
                                + "AND db.desk.floorPlan.organization.id = :organizationId "
                                + "AND db.desk.type = :type AND db.bookingDate >= :from",
                        Long.class)
                .setParameter("personId", personId)
                .setParameter("type", type)
                .setParameter("organizationId", organizationId)
                .setParameter("from", from)
                .getSingleResult()
                .longValue();
    }

    /**
     * Locks the rows of the person, the desk and the floor plan until the end of the transaction,
     * so that overlapping bookings of the person or the desk, and bookings beyond the capacity of
     * the floor plan, cannot be created in parallel. Every booking locks in this order, and saving
     * a layout changes desks before their floor plan, so no deadlock can arise.
     */
    public void lockForBooking(@NotNull final Person person, @NotNull final Desk desk,
            @NotNull final FloorPlan floorPlan) {
        entityManager.lock(person, LockModeType.PESSIMISTIC_WRITE);
        entityManager.lock(desk, LockModeType.PESSIMISTIC_WRITE);
        entityManager.lock(floorPlan, LockModeType.PESSIMISTIC_WRITE);
    }

    /**
     * Whose bookings are selected: those of a person, or those of desks of an organization.
     */
    private record Owner(UUID personId, UUID organizationId) {
    }

    /**
     * Inclusive date range; {@code null} bounds are open.
     */
    public record DateRange(LocalDate from, LocalDate to, boolean newestFirst) {
    }
}
