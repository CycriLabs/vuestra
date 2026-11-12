package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import java.text.MessageFormat;
import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityCreated;
import com.cycrilabs.vuestra.integrations.securityicons.api.boundary.SecurityIconProvider;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIconImage;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIdentifiers;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.logging.Log;

/**
 * Icons of securities, read from the configured {@link SecurityIconProvider} and stored, so
 * clients only load them from Vuestra. An icon is looked up in the background when its security
 * is created, or else with the first request, and read again in the background once it is older
 * than {@link SecurityIconsConfig#maxAge()}; the stored one is served until then. The information
 * that the provider has no icon is stored as well. If the icons are disabled or the provider
 * fails, nothing is stored and the security has no icon; reading a security never fails because
 * of its icon.
 */
@ApplicationScoped
public class SecurityIcons {
    private final SecurityIconProviders providers;
    private final SecurityIconsConfig config;
    private final SecurityIconStore store;
    private final Executor executor;
    private final Clock clock;
    /**
     * Securities whose icon is being looked up in the background.
     */
    private final Set<UUID> pending = ConcurrentHashMap.newKeySet();

    @Inject
    public SecurityIcons(final SecurityIconProviders providers, final SecurityIconsConfig config,
            final SecurityIconStore store) {
        this(providers, config, store, Executors.newSingleThreadExecutor(
                Thread.ofPlatform().name("security-icons").daemon().factory()), Clock.systemUTC());
    }

    SecurityIcons(final SecurityIconProviders providers, final SecurityIconsConfig config,
            final SecurityIconStore store, final Executor executor, final Clock clock) {
        this.providers = providers;
        this.config = config;
        this.store = store;
        this.executor = executor;
        this.clock = clock;
    }

    @PreDestroy
    void shutdown() {
        if (executor instanceof final ExecutorService service) {
            service.shutdownNow();
        }
    }

    /**
     * The stored icon of the security; if none was looked up yet, it is read from the provider
     * and stored first.
     *
     * @throws DataNotFoundException if the security does not exist or has no icon
     */
    public SecurityIconDTO read(final UUID securityId) throws DataNotFoundException {
        final SecurityIdentifiers identifiers = store.findIdentifiers(securityId)
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "No security with given ID \"{0}\" found", securityId)));
        final Optional<SecurityIconDTO> stored = store.find(securityId);
        final Optional<SecurityIconDTO> icon;
        if (stored.isPresent()) {
            if (isStale(stored.get())) {
                lookUpInBackground(securityId);
            }
            icon = stored;
        } else {
            icon = lookUp(securityId, identifiers);
        }
        return icon.filter(found -> found.getContent() != null)
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "The security with given ID \"{0}\" has no icon", securityId)));
    }

    /**
     * Whether the securities have an icon, by security id: {@code true} if one is stored,
     * {@code false} if the provider has none or the icons are disabled, {@code null} if it was
     * not looked up yet. Runs in the transaction of the caller.
     */
    public Map<UUID, Boolean> availability(final Collection<UUID> securityIds) {
        final Map<UUID, Boolean> stored = store.findAvailability(securityIds);
        final boolean enabled = isEnabled();
        final Map<UUID, Boolean> availability = new HashMap<>();
        securityIds.stream()
                .distinct()
                .forEach(id -> {
                    final Boolean available = stored.get(id);
                    if (available != null || !enabled) {
                        availability.put(id, available != null && available);
                    }
                });
        return availability;
    }

    /**
     * Whether the security has an icon, see {@link #availability(Collection)}.
     */
    public Boolean availability(final UUID securityId) {
        return availability(Set.of(securityId)).get(securityId);
    }

    void onCreated(@Observes(during = TransactionPhase.AFTER_SUCCESS) final SecurityCreated event) {
        lookUpInBackground(event.securityId());
    }

    private void lookUpInBackground(final UUID securityId) {
        if (!isEnabled() || !pending.add(securityId)) {
            return;
        }
        try {
            executor.execute(() -> {
                try {
                    lookUp(securityId);
                } finally {
                    pending.remove(securityId);
                }
            });
        } catch (final RuntimeException e) {
            pending.remove(securityId);
            Log.warnf("The icon of the security %s could not be looked up: %s", securityId,
                    e.getMessage());
        }
    }

    @ActivateRequestContext
    void lookUp(final UUID securityId) {
        store.findIdentifiers(securityId)
                .ifPresent(identifiers -> lookUp(securityId, identifiers));
    }

    /**
     * Reads the icon from the provider and stores it; empty if the icons are disabled or the
     * provider failed, in which case nothing is stored.
     */
    private Optional<SecurityIconDTO> lookUp(final UUID securityId,
            final SecurityIdentifiers identifiers) {
        final Optional<SecurityIconProvider> provider;
        try {
            provider = providers.active().filter(SecurityIconProvider::isAvailable);
        } catch (final RuntimeException e) {
            Log.warnf("No icon for the security %s: %s", identifiers.ticker(), e.getMessage());
            return Optional.empty();
        }
        if (provider.isEmpty()) {
            return Optional.empty();
        }
        final Optional<SecurityIconImage> image;
        try {
            image = provider.get().fetch(identifiers);
        } catch (final RuntimeException e) {
            Log.warnf("The icon of the security %s could not be read from %s: %s",
                    identifiers.ticker(), provider.get().id(), e.getMessage());
            return Optional.empty();
        }
        final Instant now = Instant.now(clock);
        try {
            store.save(securityId, provider.get().id(), image, now);
        } catch (final RuntimeException e) {
            Log.errorf(e, "The icon of the security %s could not be stored", identifiers.ticker());
        }
        return Optional.of(new SecurityIconDTO(securityId,
                image.map(SecurityIconImage::mediaType).orElse(null),
                image.map(SecurityIconImage::content).orElse(null), now));
    }

    private boolean isEnabled() {
        try {
            return providers.active().filter(SecurityIconProvider::isAvailable).isPresent();
        } catch (final RuntimeException e) {
            return false;
        }
    }

    private boolean isStale(final SecurityIconDTO icon) {
        return !icon.getRetrievedAt().plus(config.maxAge()).isAfter(Instant.now(clock));
    }
}
