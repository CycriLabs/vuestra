package com.cycrilabs.vuestra.persons.core.dashboards.boundary;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import com.cycrilabs.vuestra.persons.core.dashboards.entity.Widget;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequestScoped
public class WidgetsRepository {
    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(final Widget entity) {
        entityManager.persist(entity);
        entityManager.flush();
    }

    @Transactional
    public void merge(final Widget entity) {
        entityManager.merge(entity);
        entityManager.flush();
    }

    @Transactional
    public void remove(final Widget entity) {
        entityManager.remove(entity);
        entityManager.flush();
    }

    public Widget readById(final UUID id) throws DataNotFoundException {
        final Widget entity = entityManager.find(Widget.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No widget with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }
}

