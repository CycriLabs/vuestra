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

import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class DesksRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(final Desk entity) throws DuplicateEntityKeyException {
        try {
            entity.setCreator(authenticatedUser.getEmail());
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.persist(entity);
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e.getCause() instanceof ConstraintViolationException) {
                final String message = MessageFormat.format(
                        "Desk with number \"{0}\" already exists in this floor plan.",
                        entity.getDeskNumber());
                throw new DuplicateEntityKeyException(message);
            }
            throw e;
        }
    }

    public Desk readById(final UUID id) throws DataNotFoundException {
        final Desk entity = entityManager.find(Desk.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No desk with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    @Transactional
    public Desk update(final Desk entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.merge(entity);
            entityManager.flush();
        }
        return entity;
    }

    @Transactional
    public void delete(final UUID id) throws DataNotFoundException {
        final Desk entity = readById(id);
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    public List<Desk> findByFloorPlanId(final UUID floorPlanId) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Desk> cq = cb.createQuery(Desk.class);
        final Root<Desk> root = cq.from(Desk.class);

        final Predicate predicate = cb.equal(root.get(Desk_.FLOOR_PLAN).get("id"), floorPlanId);
        cq.select(root).where(predicate);

        return entityManager.createQuery(cq).getResultList();
    }
}
