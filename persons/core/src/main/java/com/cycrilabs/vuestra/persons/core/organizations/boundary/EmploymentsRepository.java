package com.cycrilabs.vuestra.persons.core.organizations.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.jpa.ext.control.LikePatterns;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeesRequestDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment_;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team_;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

/**
 * Employments of persons by organizations. An employment is <em>former</em> if it ended before
 * a given date; all other employments, including those starting in the future, are
 * <em>active</em>.
 */
@RequiredArgsConstructor
@RequestScoped
public class EmploymentsRepository {
    /**
     * Sort fields resolved on the employed person instead of the employment.
     */
    private static final Set<String> PERSON_SORT_FIELDS =
            Set.of(Person_.FIRST_NAME, Person_.LAST_NAME, Person_.EMAIL);

    /**
     * Condition for a person {@code p} who is a colleague of the person {@code :personId} on
     * {@code :date}: both have an active employment by the same organization.
     */
    private static final String IS_COLLEAGUE = """
            p.id <> :personId
              AND p.id IN (
                SELECT e.person.id FROM Employment e
                WHERE (e.endDate IS NULL OR e.endDate >= :date)
                  AND e.organization.id IN (
                    SELECT m.organization.id FROM Employment m
                    WHERE m.person.id = :personId
                      AND (m.endDate IS NULL OR m.endDate >= :date)))
            """;

    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    public void persist(@NotNull final Employment entity) throws DuplicateEntityKeyException {
        try {
            entity.setCreator(authenticatedUser.getEmail());
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.persist(entity);
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e instanceof ConstraintViolationException) {
                throw new DuplicateEntityKeyException(MessageFormat.format(
                        "Person \"{0}\" is already employed by organization \"{1}\".",
                        entity.getPerson().getId(), entity.getOrganization().getId()));
            }
            throw e;
        }
    }

    public void remove(@NotNull final Employment entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
        }
    }

    /**
     * Find an employment of the given organization, including former ones.
     */
    @NotNull
    public Employment findOne(@NotNull final UUID organizationId,
            @NotNull final UUID employmentId) throws DataNotFoundException {
        final Employment entity = entityManager.find(Employment.class, employmentId);
        if (entity == null || !organizationId.equals(entity.getOrganization().getId())) {
            throw new DataNotFoundException(MessageFormat.format(
                    "Employment \"{0}\" not found in organization \"{1}\".", employmentId,
                    organizationId));
        }
        return entity;
    }

    /**
     * Find the employment of a person by an organization, including a former one.
     */
    @NotNull
    public Optional<Employment> findByOrganizationAndPerson(@NotNull final UUID organizationId,
            @NotNull final UUID personId) {
        return entityManager.createQuery("""
                        SELECT e FROM Employment e
                        WHERE e.organization.id = :organizationId AND e.person.id = :personId""",
                        Employment.class)
                .setParameter("organizationId", organizationId)
                .setParameter("personId", personId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Find the active employments of a person, with their organization, optionally limited to
     * organizations with the given status. Ordered by organization name.
     */
    @NotNull
    public List<Employment> findActiveByPerson(@NotNull final UUID personId,
            final PersonStatus organizationStatus, @NotNull final LocalDate date) {
        final String statusCondition = organizationStatus == null ? ""
                                                                  : " AND o.status = :status";
        final TypedQuery<Employment> query = entityManager.createQuery("""
                        SELECT e FROM Employment e JOIN FETCH e.organization o
                        WHERE e.person.id = :personId
                          AND (e.endDate IS NULL OR e.endDate >= :date)"""
                        + statusCondition + " ORDER BY LOWER(o.firstName), o.id", Employment.class)
                .setParameter("personId", personId)
                .setParameter("date", date);
        if (organizationStatus != null) {
            query.setParameter("status", organizationStatus);
        }
        return query.getResultList();
    }

    /**
     * Find the other persons with an active employment by one of the organizations the person is
     * actively employed by. Ordered by last and first name.
     *
     * @param search
     *         case-insensitive search in first name, last name and email; {@code null} or blank
     *         for all
     */
    @NotNull
    public List<Person> findColleagues(@NotNull final UUID personId, final String search,
            @NotNull final LocalDate date, final int limit) {
        final String pattern = LikePatterns.contains(
                search == null ? "" : search.strip().toLowerCase());
        return entityManager.createQuery("SELECT p FROM Person p WHERE " + IS_COLLEAGUE + """
                          AND (LOWER(p.firstName) LIKE :pattern ESCAPE '\\'
                            OR LOWER(p.lastName) LIKE :pattern ESCAPE '\\'
                            OR LOWER(CONCAT(p.firstName, ' ', p.lastName))
                              LIKE :pattern ESCAPE '\\'
                            OR LOWER(p.email) LIKE :pattern ESCAPE '\\')
                        ORDER BY LOWER(p.lastName), LOWER(p.firstName), p.id""", Person.class)
                .setParameter("personId", personId)
                .setParameter("date", date)
                .setParameter("pattern", pattern)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * Find those of the given persons who are colleagues of the person, see
     * {@link #findColleagues(UUID, String, LocalDate, int)}.
     */
    @NotNull
    public Set<UUID> findColleagueIds(@NotNull final UUID personId,
            @NotNull final Collection<UUID> ids, @NotNull final LocalDate date) {
        if (ids.isEmpty()) {
            return Set.of();
        }
        return Set.copyOf(entityManager.createQuery(
                        "SELECT p.id FROM Person p WHERE " + IS_COLLEAGUE + " AND p.id IN :ids",
                        UUID.class)
                .setParameter("personId", personId)
                .setParameter("date", date)
                .setParameter("ids", ids)
                .getResultList());
    }

    /**
     * Count the active employments of each of the given organizations; organizations without
     * active employments are missing in the result.
     */
    @NotNull
    public Map<UUID, Long> countActiveByOrganizations(
            @NotNull final Collection<UUID> organizationIds, @NotNull final LocalDate date) {
        if (organizationIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT e.organization.id, COUNT(e) FROM Employment e
                        WHERE e.organization.id IN :organizationIds
                          AND (e.endDate IS NULL OR e.endDate >= :date)
                        GROUP BY e.organization.id""", Object[].class)
                .setParameter("organizationIds", organizationIds)
                .setParameter("date", date)
                .getResultStream()
                .collect(Collectors.toMap(row -> (UUID) row[0], row -> (Long) row[1]));
    }

    /**
     * Count the active employments of an organization with the given role.
     */
    public long countActiveByRole(@NotNull final UUID organizationId,
            @NotNull final OrganizationRole role, @NotNull final LocalDate date) {
        return entityManager.createQuery("""
                        SELECT COUNT(e) FROM Employment e
                        WHERE e.organization.id = :organizationId AND e.role = :role
                          AND (e.endDate IS NULL OR e.endDate >= :date)""", Long.class)
                .setParameter("organizationId", organizationId)
                .setParameter("role", role)
                .setParameter("date", date)
                .getSingleResult()
                .longValue();
    }

    /**
     * Find the employments of an organization, with their person, matching the given filter.
     * Former employments are only included if requested. Ordered by last and first name unless
     * the request sorts otherwise.
     */
    @NotNull
    public List<Employment> findByOrganization(@NotNull final UUID organizationId,
            @NotNull final EmployeesRequestDTO requestParams, @NotNull final LocalDate date) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Employment> cq = cb.createQuery(Employment.class);
        final Root<Employment> root = cq.from(Employment.class);
        @SuppressWarnings("unchecked")
        final Join<Employment, Person> person =
                (Join<Employment, Person>) root.fetch(Employment_.person);

        cq.select(root)
                .where(createPredicates(cb, cq, root, person, organizationId, requestParams,
                        date))
                .orderBy(createOrderByClauses(cb, root, person, requestParams));

        final TypedQuery<Employment> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultList();
    }

    @NotNull
    public Long countByOrganization(@NotNull final UUID organizationId,
            @NotNull final EmployeesRequestDTO requestParams, @NotNull final LocalDate date) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<Employment> root = cq.from(Employment.class);
        final Join<Employment, Person> person = root.join(Employment_.person);

        cq.select(cb.count(root))
                .where(createPredicates(cb, cq, root, person, organizationId, requestParams,
                        date));

        return entityManager.createQuery(cq).getSingleResult();
    }

    private Predicate[] createPredicates(final CriteriaBuilder cb, final CriteriaQuery<?> cq,
            final Root<Employment> root, final Join<Employment, Person> person,
            final UUID organizationId,
            final EmployeesRequestDTO requestParams, final LocalDate date) {
        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get(Employment_.organization).get(Person_.id),
                organizationId));
        if (!requestParams.isIncludeFormer()) {
            final Path<LocalDate> endDate = root.get(Employment_.endDate);
            predicates.add(cb.or(cb.isNull(endDate), cb.greaterThanOrEqualTo(endDate, date)));
        }
        if (requestParams.getTeamId() != null) {
            final Subquery<UUID> members = cq.subquery(UUID.class);
            final Root<Team> team = members.from(Team.class);
            members.select(team.join(Team_.members).get(Employment_.id))
                    .where(cb.equal(team.get(Team_.id), requestParams.getTeamId()));
            predicates.add(root.get(Employment_.id).in(members));
        }
        if (requestParams.getRole() != null) {
            predicates.add(cb.equal(root.get(Employment_.role), requestParams.getRole()));
        }
        if (requestParams.getSearch() != null && !requestParams.getSearch().isBlank()) {
            final String pattern = LikePatterns.contains(
                    requestParams.getSearch().strip().toLowerCase());
            predicates.add(cb.or(
                    cb.like(cb.lower(person.get(Person_.firstName)), pattern, LikePatterns.ESCAPE),
                    cb.like(cb.lower(person.get(Person_.lastName)), pattern, LikePatterns.ESCAPE),
                    cb.like(cb.lower(cb.concat(cb.concat(person.get(Person_.firstName), " "),
                            person.get(Person_.lastName))), pattern, LikePatterns.ESCAPE),
                    cb.like(cb.lower(person.get(Person_.email)), pattern, LikePatterns.ESCAPE)));
        }
        return predicates.toArray(Predicate[]::new);
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb,
            final Root<Employment> root, final Join<Employment, Person> person,
            final EmployeesRequestDTO requestParams) {
        if (requestParams.getSort() == null || requestParams.getSort().isEmpty()) {
            return List.of(cb.asc(cb.lower(person.get(Person_.lastName))),
                    cb.asc(cb.lower(person.get(Person_.firstName))),
                    cb.asc(root.get(Employment_.id)));
        }

        return requestParams.getSort()
                .stream()
                .map(sortParams -> {
                    final Path<Object> path = PERSON_SORT_FIELDS.contains(sortParams.getField())
                                              ? person.get(sortParams.getField())
                                              : root.get(sortParams.getField());
                    return sortParams.getOrder() == SortOrder.DESC ? cb.desc(path)
                                                                   : cb.asc(path);
                })
                .toList();
    }
}
