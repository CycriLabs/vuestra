package com.cycrilabs.vuestra.accounting.core.merchants.boundary;

import java.text.MessageFormat;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class MerchantsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Merchant entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public Stream<Merchant> findAll() {
        return entityManager.createNamedQuery(Merchant.FIND_ALL, Merchant.class)
                .getResultStream();
    }

    public Stream<Merchant> find(final Integer top, final Integer skip) {
        return entityManager.createNamedQuery(Merchant.FIND_ALL, Merchant.class)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Merchant.COUNT_ALL, Long.class)
                .getSingleResult();
    }

    public Merchant findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger the SQL request instead of getReference() for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if the entity is
        // not found; instead, null is returned
        final Merchant entity = entityManager.find(Merchant.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No Merchant with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }
}
