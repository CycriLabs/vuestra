package com.cycrilabs.vuestra.nexus.core.infrastructure.cache.boundary;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.core.infrastructure.cache.entity.CacheItem;

@RequiredArgsConstructor
@ApplicationScoped
public class CacheItemsRepository {
    private final EntityManager entityManager;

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
