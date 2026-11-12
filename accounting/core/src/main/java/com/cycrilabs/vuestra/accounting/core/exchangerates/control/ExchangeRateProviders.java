package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.integrations.exchangerates.api.boundary.ExchangeRateProvider;

/**
 * Selects the configured {@link ExchangeRateProvider}.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRateProviders {
    static final String NONE = "none";

    private final ExchangeRateSyncConfig config;
    private final Instance<ExchangeRateProvider> providers;

    /**
     * The configured provider; empty if the synchronization is disabled.
     */
    public Optional<ExchangeRateProvider> active() {
        final String id = config.provider();
        if (NONE.equals(id)) {
            return Optional.empty();
        }
        return Optional.of(providers.stream()
                .filter(provider -> provider.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ExchangeRateSyncUnavailableException(
                        "Unknown exchange-rate provider " + id)));
    }

    public ExchangeRateProvider require() {
        return active().orElseThrow(() -> new ExchangeRateSyncUnavailableException(
                "The exchange-rate synchronization is disabled"));
    }
}
