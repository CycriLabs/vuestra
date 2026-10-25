package com.cycrilabs.vuestra.accounting.core.securityicons.boundary;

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
import com.cycrilabs.vuestra.accounting.core.securityicons.entity.SecurityIcon;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class SecurityIconsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final SecurityIcon entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    /**
     * The security; empty if it does not exist.
     */
    public Optional<Security> findSecurity(final UUID id) {
        return Optional.ofNullable(entityManager.find(Security.class, id));
    }

    public Optional<SecurityIcon> findIcon(final UUID securityId) {
        return entityManager.createNamedQuery(SecurityIcon.FIND_BY_SECURITY, SecurityIcon.class)
                .setParameter("securityId", securityId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Whether the looked-up securities have an icon, by security id, without loading the
     * images; securities that were not looked up yet are left out.
     */
    public Map<UUID, Boolean> findAvailability(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return Map.of();
        }
        final Map<UUID, Boolean> availability = new HashMap<>();
        entityManager.createNamedQuery(SecurityIcon.FIND_AVAILABILITY_BY_SECURITIES,
                        Object[].class)
                .setParameter("securityIds", securityIds)
                .getResultStream()
                .forEach(row -> availability.put((UUID) row[0], (Boolean) row[1]));
        return availability;
    }
}
