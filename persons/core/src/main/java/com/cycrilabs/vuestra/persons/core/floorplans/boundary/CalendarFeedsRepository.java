package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.CalendarFeed;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class CalendarFeedsRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    public Optional<CalendarFeed> findByPersonId(@NotNull final UUID personId) {
        return entityManager.createQuery("SELECT f FROM CalendarFeed f "
                        + "WHERE f.person.id = :personId", CalendarFeed.class)
                .setParameter("personId", personId)
                .getResultStream()
                .findFirst();
    }

    public Optional<CalendarFeed> findByTokenHash(@NotNull final String tokenHash) {
        return entityManager.createQuery("SELECT f FROM CalendarFeed f JOIN FETCH f.person "
                        + "WHERE f.tokenHash = :tokenHash", CalendarFeed.class)
                .setParameter("tokenHash", tokenHash)
                .getResultStream()
                .findFirst();
    }

    /**
     * Stores a new feed, or flushes the changes of a stored one.
     */
    @Transactional
    public void save(@NotNull final CalendarFeed entity) {
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }
        if (entity.getId() == null) {
            entity.setCreator(authenticatedUser.getCreator());
            entityManager.persist(entity);
        }
        entityManager.flush();
    }

    @Transactional
    public void delete(@NotNull final CalendarFeed entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }
}
