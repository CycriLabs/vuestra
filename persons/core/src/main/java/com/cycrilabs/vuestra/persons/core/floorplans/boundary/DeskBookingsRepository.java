package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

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

    public List<DeskBooking> findByFilter(final UUID personId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        final TypedQuery<DeskBooking> query = entityManager.createNamedQuery(
                DeskBooking.FIND_BY_FILTER, DeskBooking.class);
        query.setParameter("personId", personId);
        query.setParameter("deskId", deskId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }

    public Long countByFilter(final UUID personId, final UUID deskId,
            final LocalDate startDate, final LocalDate endDate) {
        final TypedQuery<Long> query = entityManager.createNamedQuery(
                DeskBooking.COUNT_BY_FILTER, Long.class);
        query.setParameter("personId", personId);
        query.setParameter("deskId", deskId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getSingleResult();
    }
}
