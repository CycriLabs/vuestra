package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class FloorPlanClosuresRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(@NotNull final FloorPlanClosure entity) {
        entity.setCreator(authenticatedUser.getCreator());
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
            entityManager.flush();
        }
    }

    public FloorPlanClosure readById(@NotNull final UUID id) throws DataNotFoundException {
        final FloorPlanClosure entity = entityManager.find(FloorPlanClosure.class, id);
        if (entity == null) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No floor plan closure with given ID \"{0}\" found", id));
        }
        return entity;
    }

    @Transactional
    public void delete(@NotNull final FloorPlanClosure entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    /**
     * Closures of the floor plan, ordered by their start.
     */
    public List<FloorPlanClosure> findByFloorPlanId(@NotNull final UUID floorPlanId) {
        return entityManager.createQuery("SELECT c FROM FloorPlanClosure c "
                                + "WHERE c.floorPlan.id = :floorPlanId ORDER BY c.from, c.until",
                        FloorPlanClosure.class)
                .setParameter("floorPlanId", floorPlanId)
                .getResultList();
    }

    /**
     * Closures of the floor plans that end on or after the date, ordered by their start.
     */
    public List<FloorPlanClosure> findEndingFrom(@NotNull final Collection<UUID> floorPlanIds,
            @NotNull final LocalDate from) {
        if (floorPlanIds.isEmpty()) {
            return List.of();
        }
        return entityManager.createQuery("SELECT c FROM FloorPlanClosure c "
                                + "WHERE c.floorPlan.id IN :floorPlanIds AND c.until >= :from "
                                + "ORDER BY c.from, c.until",
                        FloorPlanClosure.class)
                .setParameter("floorPlanIds", floorPlanIds)
                .setParameter("from", from)
                .getResultList();
    }

    /**
     * Closures of the floor plans that overlap the inclusive date range, ordered by their start.
     */
    public List<FloorPlanClosure> findOverlapping(@NotNull final Collection<UUID> floorPlanIds,
            @NotNull final LocalDate from, @NotNull final LocalDate until) {
        if (floorPlanIds.isEmpty()) {
            return List.of();
        }
        return entityManager.createQuery("SELECT c FROM FloorPlanClosure c "
                                + "WHERE c.floorPlan.id IN :floorPlanIds AND c.until >= :from "
                                + "AND c.from <= :until ORDER BY c.from, c.until",
                        FloorPlanClosure.class)
                .setParameter("floorPlanIds", floorPlanIds)
                .setParameter("from", from)
                .setParameter("until", until)
                .getResultList();
    }
}
