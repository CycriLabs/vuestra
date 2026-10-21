package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.marketdata.boundary.MarketDataRepository;
import com.cycrilabs.vuestra.accounting.core.marketdata.entity.SecurityFundamentals;

/**
 * Stored snapshots of the key figures of securities; every call runs in a transaction of its own,
 * so callers can read the provider outside of a transaction.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityFundamentalsStore {
    private final MarketDataRepository repository;
    private final SecurityFundamentalsMapper mapper;

    /**
     * The stored snapshot of the security; empty if none is stored.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Optional<SecurityFundamentalsDTO> find(final UUID securityId) {
        return repository.findFundamentals(securityId).map(mapper::toDTO);
    }

    /**
     * Stores the snapshot of the security of {@link SecurityFundamentalsDTO#getSecurityId()},
     * replacing the stored one unless that one was retrieved later; nothing is stored if the
     * security was deleted in the meantime.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void save(final SecurityFundamentalsDTO fundamentals) {
        final Optional<SecurityFundamentals> stored =
                repository.findFundamentals(fundamentals.getSecurityId());
        if (stored.isPresent()) {
            if (!stored.get().getRetrievedAt().isAfter(fundamentals.getRetrievedAt())) {
                mapper.patchEntity(fundamentals, stored.get());
            }
            return;
        }
        repository.findSecurity(fundamentals.getSecurityId()).ifPresent(security -> {
            final SecurityFundamentals entity = new SecurityFundamentals();
            entity.setSecurity(security);
            mapper.patchEntity(fundamentals, entity);
            repository.persist(entity);
        });
    }
}
