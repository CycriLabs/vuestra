package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.core.securityicons.boundary.SecurityIconsRepository;
import com.cycrilabs.vuestra.accounting.core.securityicons.entity.SecurityIcon;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIconImage;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIdentifiers;

/**
 * Stored icons of securities; reading and saving a single icon runs in a transaction of its own,
 * so callers can read the provider outside of a transaction.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityIconStore {
    private final SecurityIconsRepository repository;
    private final SecurityIdentifiersMapper mapper;

    /**
     * The identifiers of the security; empty if it does not exist.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Optional<SecurityIdentifiers> findIdentifiers(final UUID securityId) {
        return repository.findSecurity(securityId).map(mapper::toIdentifiers);
    }

    /**
     * The stored icon of the security, without content if the provider had none; empty if it
     * was not looked up yet.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Optional<SecurityIconDTO> find(final UUID securityId) {
        return repository.findIcon(securityId)
                .map(icon -> new SecurityIconDTO(securityId, icon.getMediaType(),
                        icon.getContent(), icon.getRetrievedAt()));
    }

    /**
     * Whether the looked-up securities have an icon, by security id; securities that were not
     * looked up yet are left out. Runs in the transaction of the caller.
     */
    @Transactional
    public Map<UUID, Boolean> findAvailability(final Collection<UUID> securityIds) {
        return repository.findAvailability(securityIds);
    }

    /**
     * Stores the result of a lookup, replacing the stored one; nothing is stored if the security
     * was deleted in the meantime.
     *
     * @param image the icon; empty if the provider has none
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void save(final UUID securityId, final String provider,
            final Optional<SecurityIconImage> image, final Instant retrievedAt) {
        final Optional<SecurityIcon> stored = repository.findIcon(securityId);
        if (stored.isPresent()) {
            apply(stored.get(), provider, image, retrievedAt);
            return;
        }
        repository.findSecurity(securityId).ifPresent(security -> {
            final SecurityIcon icon = new SecurityIcon();
            icon.setSecurity(security);
            apply(icon, provider, image, retrievedAt);
            repository.persist(icon);
        });
    }

    private static void apply(final SecurityIcon icon, final String provider,
            final Optional<SecurityIconImage> image, final Instant retrievedAt) {
        icon.setProvider(provider);
        icon.setMediaType(image.map(SecurityIconImage::mediaType).orElse(null));
        icon.setContent(image.map(SecurityIconImage::content).orElse(null));
        icon.setRetrievedAt(retrievedAt);
    }
}
