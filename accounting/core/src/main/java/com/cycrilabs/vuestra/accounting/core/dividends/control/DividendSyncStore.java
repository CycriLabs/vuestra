package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.core.dividends.boundary.DividendsRepository;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.DividendSyncState;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Database access of the dividend synchronization; every call runs in a transaction of its own.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DividendSyncStore {
    private final DividendsRepository repository;
    private final Instance<DividendSyncSelection> selections;

    /**
     * Counts of the stored events of a security.
     */
    public record Saved(int created, int updated) {
    }

    /**
     * The securities of all {@link DividendSyncSelection selections}, ordered by id.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Set<UUID> selectedSecurityIds() {
        final Set<UUID> securityIds = new TreeSet<>();
        selections.forEach(selection -> securityIds.addAll(selection.securityIds()));
        return securityIds;
    }

    /**
     * The existing securities of the ids, ordered like the ids; unknown ids are left out.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public List<DividendSyncTarget> targets(final Collection<UUID> securityIds) {
        final Map<UUID, DividendSyncState> states = repository.findSyncStates(securityIds);
        return securityIds.stream()
                .map(repository::findSecurity)
                .flatMap(Optional::stream)
                .map(security -> new DividendSyncTarget(security.getId(), security.getTicker(),
                        new InstrumentIdentity(security.getTicker(),
                                security.getExchangeOperatingMic(), security.getIsin()),
                        Optional.ofNullable(states.get(security.getId()))
                                .map(DividendSyncState::getLastSuccessAt)
                                .orElse(null)))
                .toList();
    }

    /**
     * The latest successful synchronization of any security; {@code null} if there was none.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Instant lastSuccessAt() {
        return repository.findLastSyncSuccess().orElse(null);
    }

    /**
     * Stores the read events of a security and records the successful attempt in one
     * transaction; nothing is stored if the security was deleted in the meantime.
     *
     * @param events valid events
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Saved save(final UUID securityId, final List<DividendEventDTO> events,
            final String provider, final Instant retrievedAt) {
        final Optional<Security> security = repository.findSecurity(securityId);
        if (security.isEmpty()) {
            return new Saved(0, 0);
        }
        int created = 0;
        int updated = 0;
        for (final DividendEventDTO event : events) {
            switch (repository.upsert(security.get(), event, provider, retrievedAt)) {
                case CREATED -> created++;
                case UPDATED -> updated++;
                case UNCHANGED -> {
                    // already stored
                }
            }
        }
        repository.recordSyncAttempt(security.get(), retrievedAt, null);
        return new Saved(created, updated);
    }

    /**
     * Records a failed attempt to synchronize the dividends of a security; the stored dividends
     * are kept. Nothing is recorded if the security was deleted in the meantime.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void recordFailure(final UUID securityId, final Instant attemptedAt,
            final String error) {
        repository.findSecurity(securityId)
                .ifPresent(security -> repository.recordSyncAttempt(security, attemptedAt,
                        error));
    }
}
