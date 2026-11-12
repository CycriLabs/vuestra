package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.integrations.securityicons.api.boundary.SecurityIconProvider;

/**
 * Selects the configured {@link SecurityIconProvider}.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityIconProviders {
    static final String NONE = "none";

    private final SecurityIconsConfig config;
    private final Instance<SecurityIconProvider> providers;

    /**
     * The configured provider; empty if the icons are disabled.
     *
     * @throws IllegalStateException if no provider has the configured id
     */
    public Optional<SecurityIconProvider> active() {
        final String id = config.provider();
        if (NONE.equals(id)) {
            return Optional.empty();
        }
        return Optional.of(providers.stream()
                .filter(provider -> provider.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Unknown security icon provider " + id)));
    }
}
