package com.cycrilabs.vuestra.accounting.core.earnings.boundary;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsMerge;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsSyncState;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class EarningsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    /**
     * The security; empty if it does not exist.
     */
    public Optional<Security> findSecurity(final UUID id) {
        return Optional.ofNullable(entityManager.find(Security.class, id));
    }

    /**
     * The existing securities of the ids.
     */
    public List<Security> findSecurities(final Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return entityManager.createQuery("SELECT s FROM Security s WHERE s.id IN :ids",
                        Security.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    /**
     * Stores an earnings event read from a provider by the rules of {@link EarningsMerge}: an
     * event of an unknown quarter is created and added to the stored events, the stored event of
     * a known quarter updated.
     *
     * @param stored the stored events of the security, see {@link #findEvents(UUID)}
     * @param event a valid event; without currency, the currency of the security is stored
     */
    public EarningsMerge.Result upsert(final Security security, final List<EarningsEvent> stored,
            final EarningsEventDTO event, final String provider, final Instant retrievedAt) {
        final Optional<EarningsEvent> existing = EarningsMerge.find(stored, event);
        if (existing.isPresent()) {
            return EarningsMerge.apply(event, existing.get(), provider, retrievedAt);
        }
        final EarningsEvent created = new EarningsEvent();
        created.setSecurity(security);
        created.setCurrency(security.getCurrency());
        EarningsMerge.apply(event, created, provider, retrievedAt);
        created.setCreator(authenticatedUser.getCreator());
        entityManager.persist(created);
        stored.add(created);
        return EarningsMerge.Result.CREATED;
    }

    /**
     * The stored events of the security, ordered by announcement date; the list can be changed.
     */
    public List<EarningsEvent> findEvents(final UUID securityId) {
        return entityManager.createNamedQuery(EarningsEvent.FIND_BY_SECURITY, EarningsEvent.class)
                .setParameter("securityId", securityId)
                .getResultList();
    }

    /**
     * The stored events of the securities announced in the period, both days included, ordered
     * by announcement date and ticker.
     */
    public List<EarningsEvent> findEventsAnnouncedIn(final Collection<UUID> securityIds,
            final LocalDate start, final LocalDate end) {
        if (securityIds.isEmpty()) {
            return List.of();
        }
        return entityManager.createNamedQuery(EarningsEvent.FIND_ANNOUNCED_IN,
                        EarningsEvent.class)
                .setParameter("securityIds", securityIds)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    /**
     * The securities among the given ones with any stored event.
     */
    public Set<UUID> findSecurityIdsWithEvents(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(entityManager.createNamedQuery(
                        EarningsEvent.FIND_SECURITY_IDS_WITH_EVENTS, UUID.class)
                .setParameter("securityIds", securityIds)
                .getResultList());
    }

    /**
     * The synchronization states of the securities by security id; securities that were never
     * synchronized are left out.
     */
    public Map<UUID, EarningsSyncState> findSyncStates(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return Map.of();
        }
        final Map<UUID, EarningsSyncState> states = new HashMap<>();
        entityManager.createNamedQuery(EarningsSyncState.FIND_BY_SECURITIES,
                        EarningsSyncState.class)
                .setParameter("securityIds", securityIds)
                .getResultStream()
                .forEach(state -> states.put(state.getSecurity().getId(), state));
        return states;
    }

    /**
     * The latest successful synchronization of any security; empty if there was none.
     */
    public Optional<Instant> findLastSyncSuccess() {
        return Optional.ofNullable(entityManager.createNamedQuery(
                EarningsSyncState.FIND_LAST_SUCCESS, Instant.class).getSingleResult());
    }

    /**
     * Records an attempt to synchronize the earnings of the security.
     *
     * @param error the reason the attempt failed; {@code null} if it succeeded
     */
    public void recordSyncAttempt(final Security security, final Instant attemptedAt,
            final String error) {
        final EarningsSyncState state = findSyncStates(List.of(security.getId()))
                .get(security.getId());
        final EarningsSyncState target = state == null ? new EarningsSyncState() : state;
        target.setLastAttemptAt(attemptedAt);
        target.setLastError(error);
        if (error == null) {
            target.setLastSuccessAt(attemptedAt);
        }
        if (state == null) {
            target.setSecurity(security);
            target.setCreator(authenticatedUser.getCreator());
            entityManager.persist(target);
        }
    }
}
