package com.cycrilabs.vuestra.nexus.core.infrastructure.cache.boundary;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import com.cycrilabs.vuestra.nexus.core.infrastructure.cache.entity.CacheItem;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class CacheItemsRepository {
    @Inject
    @PersistenceUnit("ai-nexus")
    EntityManager entityManager;

    public CacheItem findByChecksum(final String checksum) {
        try {
            return entityManager.createNamedQuery(CacheItem.FIND_BY_CHECKSUM, CacheItem.class)
                    .setParameter(CacheItem.COLUMN_CHECKSUM, checksum)
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    public void persist(final CacheItem entity) {
        entityManager.persist(entity);
    }
}
