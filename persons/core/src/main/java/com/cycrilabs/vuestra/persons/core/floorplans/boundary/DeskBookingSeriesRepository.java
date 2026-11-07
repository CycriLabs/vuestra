package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSeries;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingSeriesRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(@NotNull final DeskBookingSeries entity) {
        entity.setCreator(authenticatedUser.getCreator());
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
            entityManager.flush();
        }
    }

    public DeskBookingSeries readById(@NotNull final UUID id) throws DataNotFoundException {
        final DeskBookingSeries entity = entityManager.find(DeskBookingSeries.class, id);
        if (entity == null) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No desk booking series with given ID \"{0}\" found", id));
        }
        return entity;
    }

    /**
     * Flushes the changes of the series.
     */
    @Transactional
    public void update(@NotNull final DeskBookingSeries entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.flush();
        }
    }
}
