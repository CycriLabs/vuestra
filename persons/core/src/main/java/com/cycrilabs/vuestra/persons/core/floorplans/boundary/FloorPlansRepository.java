package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk_;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan_;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlansRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(@NotNull final FloorPlan entity) {
        entity.setCreator(authenticatedUser.getCreator());
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
            entityManager.flush();
        }
    }

    public FloorPlan readById(@NotNull final UUID id) throws DataNotFoundException {
        final FloorPlan entity = entityManager.find(FloorPlan.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No floor plan with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    /**
     * Flushes the changes of the floor plan, which increments its version.
     *
     * @throws FloorPlanVersionConflictException
     *         if the floor plan has been changed concurrently
     */
    @Transactional
    public FloorPlan update(@NotNull final FloorPlan entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            try {
                entityManager.flush();
            } catch (final OptimisticLockException e) {
                throw new FloorPlanVersionConflictException(MessageFormat.format(
                        "Floor plan \"{0}\" has been changed by someone else.", entity.getId()));
            }
        }
        return entity;
    }

    /**
     * Deletes the floor plan; the database deletes its desks and their bookings.
     */
    @Transactional
    public void delete(@NotNull final FloorPlan entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    public List<FloorPlan> findByOrganizationId(@NotNull final UUID organizationId) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<FloorPlan> cq = cb.createQuery(FloorPlan.class);
        final Root<FloorPlan> root = cq.from(FloorPlan.class);
        cq.select(root)
                .where(cb.equal(root.get(FloorPlan_.organization).get(Person_.id),
                        organizationId))
                .orderBy(cb.asc(root.get(FloorPlan_.name)));
        return entityManager.createQuery(cq).getResultList();
    }

    public Long countByOrganizationId(@NotNull final UUID organizationId) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<FloorPlan> root = cq.from(FloorPlan.class);
        cq.select(cb.count(root))
                .where(cb.equal(root.get(FloorPlan_.organization).get(Person_.id),
                        organizationId));
        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Number of desks per floor plan and type; floor plans and types without desks are missing.
     */
    public Map<UUID, Map<DeskType, Long>> countDesks(
            @NotNull final Collection<UUID> floorPlanIds) {
        if (floorPlanIds.isEmpty()) {
            return Map.of();
        }
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
        final Root<Desk> root = cq.from(Desk.class);
        final Path<UUID> floorPlanId = root.get(Desk_.floorPlan).get(FloorPlan_.id);
        final Path<DeskType> type = root.get(Desk_.type);
        cq.multiselect(floorPlanId, type, cb.count(root))
                .where(floorPlanId.in(floorPlanIds))
                .groupBy(floorPlanId, type);
        final Map<UUID, Map<DeskType, Long>> counts = new HashMap<>();
        for (final Tuple tuple : entityManager.createQuery(cq).getResultList()) {
            counts.computeIfAbsent(tuple.get(0, UUID.class),
                            id -> new EnumMap<>(DeskType.class))
                    .put(tuple.get(1, DeskType.class), tuple.get(2, Long.class));
        }
        return counts;
    }
}
