package com.cycrilabs.vuestra.accounting.core.tags.boundary;

import java.text.MessageFormat;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class TagsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Tag entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public Stream<Tag> findAll() {
        return entityManager.createNamedQuery(Tag.FIND_ALL, Tag.class)
                .getResultStream();
    }

    public Stream<Tag> find(final Integer top, final Integer skip) {
        return entityManager.createNamedQuery(Tag.FIND_ALL, Tag.class)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Tag.COUNT_ALL, Long.class)
                .getSingleResult();
    }

    public Tag findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger the SQL request instead of getReference() for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if the entity is
        // not found; instead, null is returned
        final Tag entity = entityManager.find(Tag.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No Tag with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }
}
