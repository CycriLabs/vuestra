package com.cycrilabs.vuestra.accounting.core.dividends.boundary;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendMerge;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.DividendSyncState;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.SecurityDividend;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class DividendsRepository {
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
     * Stores a dividend event read from a provider by the rules of {@link DividendMerge}: an
     * unknown event of the security and ex date is created, a known one updated.
     *
     * @param event a valid event; without currency, the currency of the security is stored
     */
    public DividendMerge.Result upsert(final Security security, final DividendEventDTO event,
            final String provider, final Instant retrievedAt) {
        final Optional<SecurityDividend> stored = findDividend(security.getId(),
                event.getExDate());
        if (stored.isPresent()) {
            return DividendMerge.apply(event, stored.get(), provider, retrievedAt);
        }
        final SecurityDividend created = new SecurityDividend();
        created.setSecurity(security);
        created.setExDate(event.getExDate());
        created.setCurrency(security.getCurrency());
        DividendMerge.apply(event, created, provider, retrievedAt);
        created.setCreator(authenticatedUser.getCreator());
        entityManager.persist(created);
        return DividendMerge.Result.CREATED;
    }

    public Optional<SecurityDividend> findDividend(final UUID securityId,
            final LocalDate exDate) {
        return entityManager.createNamedQuery(SecurityDividend.FIND_BY_SECURITY_AND_EX_DATE,
                        SecurityDividend.class)
                .setParameter("securityId", securityId)
                .setParameter("exDate", exDate)
                .getResultStream()
                .findFirst();
    }

    /**
     * The stored events of the securities, ordered by ex date.
     */
    public List<SecurityDividend> findDividends(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return List.of();
        }
        return entityManager.createNamedQuery(SecurityDividend.FIND_BY_SECURITIES,
                        SecurityDividend.class)
                .setParameter("securityIds", securityIds)
                .getResultList();
    }

    /**
     * The stored events paid, or expected to be paid, in the period, both days included; an
     * event without payment date counts on its ex date. Ordered by that date.
     */
    public List<SecurityDividend> findDividendsPaidIn(final LocalDate start,
            final LocalDate end) {
        return entityManager.createNamedQuery(SecurityDividend.FIND_IN_PAYMENT_PERIOD,
                        SecurityDividend.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    /**
     * The ex date of the oldest stored event of the security; empty if none is stored.
     */
    public Optional<LocalDate> findOldestExDate(final UUID securityId) {
        return Optional.ofNullable(entityManager.createNamedQuery(
                        SecurityDividend.FIND_OLDEST_EX_DATE, LocalDate.class)
                .setParameter("securityId", securityId)
                .getSingleResult());
    }

    /**
     * The synchronization states of the securities by security id; securities that were never
     * synchronized are left out.
     */
    public Map<UUID, DividendSyncState> findSyncStates(final Collection<UUID> securityIds) {
        if (securityIds.isEmpty()) {
            return Map.of();
        }
        final Map<UUID, DividendSyncState> states = new HashMap<>();
        entityManager.createNamedQuery(DividendSyncState.FIND_BY_SECURITIES,
                        DividendSyncState.class)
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
                DividendSyncState.FIND_LAST_SUCCESS, Instant.class).getSingleResult());
    }

    /**
     * Records an attempt to synchronize the dividends of the security.
     *
     * @param error the reason the attempt failed; {@code null} if it succeeded
     */
    public void recordSyncAttempt(final Security security, final Instant attemptedAt,
            final String error) {
        final DividendSyncState state = findSyncStates(List.of(security.getId()))
                .get(security.getId());
        final DividendSyncState target = state == null ? new DividendSyncState() : state;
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
