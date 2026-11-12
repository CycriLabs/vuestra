package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.integrations.marketdata.api.boundary.MarketDataProvider;

/**
 * Selects the configured {@link MarketDataProvider}.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class MarketDataProviders {
    static final String NONE = "none";

    private final MarketDataConfig config;
    private final Instance<MarketDataProvider> providers;

    /**
     * The configured provider; empty if market data is disabled.
     */
    public Optional<MarketDataProvider> active() {
        final String id = config.provider();
        if (NONE.equals(id)) {
            return Optional.empty();
        }
        return Optional.of(providers.stream()
                .filter(provider -> provider.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new MarketDataUnavailableException(
                        "Unknown market data provider " + id)));
    }

    public MarketDataProvider require() {
        return active().orElseThrow(
                () -> new MarketDataUnavailableException("Market data is disabled"));
    }
}
