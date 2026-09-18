package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(final DeskBooking entity) throws DuplicateEntityKeyException {
        try {
            entity.setCreator(authenticatedUser.getEmail());
            if (!requestExecutionContext.isValidateOnly()) {
                entityManager.persist(entity);
                entityManager.flush();
            }
        } catch (final PersistenceException e) {
            if (e.getCause() instanceof ConstraintViolationException) {
                final String message = MessageFormat.format(
                        "Desk is already booked for date \"{0}\".",
                        entity.getBookingDate());
                throw new DuplicateEntityKeyException(message);
            }
            throw e;
        }
    }

    public DeskBooking readById(final UUID id) throws DataNotFoundException {
        final DeskBooking entity = entityManager.find(DeskBooking.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No desk booking with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    @Transactional
    public void delete(final UUID id) throws DataNotFoundException {
        final DeskBooking entity = readById(id);
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }

    public List<DeskBooking> findByFloorPlanAndDate(final UUID floorPlanId, final LocalDate date) {
        final TypedQuery<DeskBooking> query = entityManager.createNamedQuery(
                DeskBooking.FIND_BY_FLOOR_PLAN_AND_DATE, DeskBooking.class);
        query.setParameter("floorPlanId", floorPlanId);
        query.setParameter("bookingDate", date);
        return query.getResultList();
    }

    public boolean existsByDeskAndDate(final UUID deskId, final LocalDate date) {
        final TypedQuery<DeskBooking> query = entityManager.createNamedQuery(
                DeskBooking.FIND_BY_DESK_AND_DATE, DeskBooking.class);
        query.setParameter("deskId", deskId);
        query.setParameter("bookingDate", date);
        return !query.getResultList().isEmpty();
    }

    public List<DeskBooking> findByFilter(final UUID userId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        final TypedQuery<DeskBooking> query = entityManager.createNamedQuery(
                DeskBooking.FIND_BY_FILTER, DeskBooking.class);
        query.setParameter("userId", userId);
        query.setParameter("deskId", deskId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }

    public Long countByFilter(final UUID userId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        final TypedQuery<Long> query = entityManager.createNamedQuery(
                DeskBooking.COUNT_BY_FILTER, Long.class);
        query.setParameter("userId", userId);
        query.setParameter("deskId", deskId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getSingleResult();
    }
}
