package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetProviderSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.SecurityFundamentalsStore;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Database access of the price synchronization; every call runs in a transaction of its own.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityPriceSyncStore {
    private final InvestmentsRepository repository;
    private final SecuritiesService securitiesService;
    private final Instance<SecurityPriceSyncSelection> selections;
    private final SecurityFundamentalsStore fundamentalsStore;

    /**
     * The securities of all {@link SecurityPriceSyncSelection selections}, ordered by id.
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
    public List<SecurityPriceSyncTarget> targets(final Collection<UUID> securityIds) {
        return securityIds.stream()
                .map(this::findSecurity)
                .filter(Objects::nonNull)
                .map(security -> new SecurityPriceSyncTarget(security.getId(),
                        security.getTicker(), security.getCurrency(),
                        new InstrumentIdentity(security.getTicker(),
                                security.getExchangeOperatingMic(), security.getIsin())))
                .toList();
    }

    private Security findSecurity(final UUID id) {
        try {
            return repository.findSecurity(id);
        } catch (final DataNotFoundException e) {
            return null;
        }
    }

    /**
     * Applies a retrieved price by the rules of
     * {@link SecuritiesService#setProviderPrice provider prices} in a transaction of its own; an
     * existing price is replaced at most, never deleted.
     *
     * @return the price of the security on the day after applying the given one
     */
    public SecurityPriceDTO setPrice(final UUID securityId,
            final SetProviderSecurityPriceDTO price) throws DataNotFoundException {
        return securitiesService.setProviderPrice(securityId, price);
    }

    /**
     * Stores the key figures read with the price as the latest snapshot of the security, in a
     * transaction of its own.
     */
    public void setFundamentals(final UUID securityId,
            final SecurityFundamentalsDTO fundamentals) {
        fundamentals.setSecurityId(securityId);
        fundamentalsStore.save(fundamentals);
    }

    /**
     * Records an attempt to synchronize the price of a security; nothing is recorded if the
     * security was deleted in the meantime.
     *
     * @param error the reason the attempt failed; {@code null} if it succeeded
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void recordAttempt(final UUID securityId, final Instant attemptedAt,
            final String error) {
        final Security security = findSecurity(securityId);
        if (security == null) {
            return;
        }
        security.setPriceSyncLastAttemptAt(attemptedAt);
        security.setPriceSyncLastError(error);
        if (error == null) {
            security.setPriceSyncLastSuccessAt(attemptedAt);
        }
    }
}
