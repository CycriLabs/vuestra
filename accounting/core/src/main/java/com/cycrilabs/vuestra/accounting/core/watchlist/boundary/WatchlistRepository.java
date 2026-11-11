package com.cycrilabs.vuestra.accounting.core.watchlist.boundary;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class WatchlistRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final WatchlistEntry entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void remove(final WatchlistEntry entity) {
        entityManager.remove(entity);
    }

    /**
     * Finds all entries with their securities and groups, ordered by ticker.
     */
    public List<WatchlistEntry> findAll() {
        return entityManager.createNamedQuery(WatchlistEntry.FIND_ALL, WatchlistEntry.class)
                .getResultList();
    }

    public Optional<WatchlistEntry> findBySecurity(final UUID securityId) {
        return entityManager.createNamedQuery(WatchlistEntry.FIND_BY_SECURITY,
                        WatchlistEntry.class)
                .setParameter("securityId", securityId)
                .getResultStream()
                .findFirst();
    }

    public void persistGroup(final WatchlistGroup entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void removeGroup(final WatchlistGroup entity) {
        entityManager.remove(entity);
    }

    /**
     * Finds all groups in their order.
     */
    public List<WatchlistGroup> findGroups() {
        return entityManager.createNamedQuery(WatchlistGroup.FIND_ALL, WatchlistGroup.class)
                .getResultList();
    }

    /**
     * Counts the watched securities per group; groups without securities are left out.
     */
    public Map<UUID, Long> countEntriesByGroup() {
        final List<Object[]> rows = entityManager.createNativeQuery("""
                        SELECT group_id, COUNT(*) FROM {h-schema}watchlist_entry_groups
                        GROUP BY group_id""", Object[].class)
                .getResultList();
        return rows.stream()
                .collect(Collectors.toMap(row -> (UUID) row[0],
                        row -> ((Number) row[1]).longValue()));
    }
}
