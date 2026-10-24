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
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk_;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan_;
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
    public void persist(@NotNull final Desk entity) throws DuplicateEntityKeyException {
        try {
            entity.setCreator(authenticatedUser.getCreator());
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.persist(entity);
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e instanceof ConstraintViolationException) {
                throw new DuplicateEntityKeyException(MessageFormat.format(
                        "Desk with number \"{0}\" or marker \"{1}\" already exists in this "
                                + "floor plan.", entity.getDeskNumber(), entity.getMarkerId()));
            }
            throw e;
        }
    }

    public Desk readById(@NotNull final UUID id) throws DataNotFoundException {
        final Desk entity = entityManager.find(Desk.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No desk with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    /**
     * Deletes the desk; the database deletes its bookings.
     */
    @Transactional
    public void delete(@NotNull final Desk entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    public List<Desk> findByFloorPlanId(@NotNull final UUID floorPlanId) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Desk> cq = cb.createQuery(Desk.class);
        final Root<Desk> root = cq.from(Desk.class);
        cq.select(root)
                .where(cb.equal(root.get(Desk_.floorPlan).get(FloorPlan_.id), floorPlanId))
                .orderBy(cb.asc(root.get(Desk_.deskNumber)));
        return entityManager.createQuery(cq).getResultList();
    }
}
