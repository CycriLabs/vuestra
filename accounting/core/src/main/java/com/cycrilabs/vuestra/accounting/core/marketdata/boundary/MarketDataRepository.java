package com.cycrilabs.vuestra.accounting.core.marketdata.boundary;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.marketdata.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class MarketDataRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final SecurityFundamentals entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    /**
     * The security; empty if it does not exist.
     */
    public Optional<Security> findSecurity(final UUID id) {
        return Optional.ofNullable(entityManager.find(Security.class, id));
    }

    public Optional<SecurityFundamentals> findFundamentals(final UUID securityId) {
        return entityManager.createNamedQuery(SecurityFundamentals.FIND_BY_SECURITY,
                        SecurityFundamentals.class)
                .setParameter("securityId", securityId)
                .getResultStream()
                .findFirst();
    }

    /**
     * The stored snapshots of the securities by security id; securities without one are left out.
     */
    public Map<UUID, SecurityFundamentals> findFundamentals(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return Map.of();
        }
        final Map<UUID, SecurityFundamentals> fundamentals = new HashMap<>();
        entityManager.createNamedQuery(SecurityFundamentals.FIND_BY_SECURITIES,
                        SecurityFundamentals.class)
                .setParameter("securityIds", securityIds)
                .getResultStream()
                .forEach(snapshot -> fundamentals.put(snapshot.getSecurity().getId(), snapshot));
        return fundamentals;
    }
}
