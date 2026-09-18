package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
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
    public void persist(final FloorPlan entity) throws DuplicateEntityKeyException {
        try {
            entity.setCreator(authenticatedUser.getEmail());
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.persist(entity);
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e.getCause() instanceof ConstraintViolationException) {
                final String message = MessageFormat.format(
                        "Floor plan with office name \"{0}\" already exists.",
                        entity.getOfficeName());
                throw new DuplicateEntityKeyException(message);
            }
            throw e;
        }
    }

    public FloorPlan readById(final UUID id) throws DataNotFoundException {
        final FloorPlan entity = entityManager.find(FloorPlan.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No floor plan with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    @Transactional
    public FloorPlan update(final FloorPlan entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.merge(entity);
            entityManager.flush();
        }
        return entity;
    }

    @Transactional
    public void delete(final UUID id) throws DataNotFoundException {
        final FloorPlan entity = readById(id);
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    public List<FloorPlan> findByOrganizationId(final UUID organizationId) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<FloorPlan> cq = cb.createQuery(FloorPlan.class);
        final Root<FloorPlan> root = cq.from(FloorPlan.class);

        if (organizationId != null) {
            final Predicate predicate =
                    cb.equal(root.get(FloorPlan_.ORGANIZATION_ID), organizationId);
            cq.select(root).where(predicate);
        } else {
            cq.select(root);
        }

        return entityManager.createQuery(cq).getResultList();
    }

    public Long countByOrganizationId(final UUID organizationId) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<FloorPlan> root = query.from(FloorPlan.class);

        if (organizationId != null) {
            final Predicate predicate =
                    cb.equal(root.get(FloorPlan_.ORGANIZATION_ID), organizationId);
            query.select(cb.count(root)).where(predicate);
        } else {
            query.select(cb.count(root));
        }

        return entityManager.createQuery(query).getSingleResult();
    }
}
