package com.cycrilabs.vuestra.accounting.core.institutions.boundary;

import java.text.MessageFormat;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.institutions.entity.Institution;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class InstitutionsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Institution entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public Stream<Institution> findAll() {
        return entityManager.createNamedQuery(Institution.FIND_ALL, Institution.class)
                .getResultStream();
    }

    public Stream<Institution> find(final Integer top, final Integer skip) {
        return entityManager.createNamedQuery(Institution.FIND_ALL, Institution.class)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Institution.COUNT_ALL, Long.class)
                .getSingleResult();
    }

    public Institution findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger the SQL request instead of getReference() for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if the entity is
        // not found; instead, null is returned
        final Institution entity = entityManager.find(Institution.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No Institution with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }
}
