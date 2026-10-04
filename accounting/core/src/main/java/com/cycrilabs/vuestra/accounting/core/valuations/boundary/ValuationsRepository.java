package com.cycrilabs.vuestra.accounting.core.valuations.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class ValuationsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Valuation entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void remove(final Valuation entity) {
        entityManager.remove(entity);
    }

    public Valuation findById(final UUID id) throws DataNotFoundException {
        final Valuation entity = entityManager.find(Valuation.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No valuation with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public List<Valuation> findByAccount(final UUID accountId) {
        return entityManager.createNamedQuery(Valuation.FIND_BY_ACCOUNT, Valuation.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }
}
