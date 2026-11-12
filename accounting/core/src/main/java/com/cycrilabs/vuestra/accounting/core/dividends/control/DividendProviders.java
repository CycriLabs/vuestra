package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.util.Optional;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.integrations.dividends.api.boundary.DividendDataProvider;

/**
 * Selects the configured {@link DividendDataProvider}.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DividendProviders {
    static final String NONE = "none";

    private final DividendsConfig config;
    private final Instance<DividendDataProvider> providers;

    /**
     * The configured provider; empty if dividend data is disabled or the provider is not
     * {@link DividendDataProvider#isAvailable() available}.
     *
     * @throws DividendDataUnavailableException if no provider has the configured id
     */
    public Optional<DividendDataProvider> active() {
        return select(config.provider(), providers.stream());
    }

    /**
     * The configured provider.
     *
     * @throws DividendDataUnavailableException if dividend data is disabled, the provider is not
     *         available or unknown
     */
    public DividendDataProvider require() {
        final String id = config.provider();
        return active().orElseThrow(() -> new DividendDataUnavailableException(NONE.equals(id)
                ? "Dividend data is disabled"
                : "The dividend data provider " + id + " is not configured"));
    }

    /**
     * The provider of the id among the providers; empty for {@code none} or if the provider is
     * not available.
     *
     * @throws DividendDataUnavailableException if no provider has the id
     */
    static Optional<DividendDataProvider> select(final String id,
            final Stream<DividendDataProvider> providers) {
        if (NONE.equals(id)) {
            return Optional.empty();
        }
        final DividendDataProvider provider = providers
                .filter(candidate -> candidate.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new DividendDataUnavailableException(
                        "Unknown dividend data provider " + id));
        return provider.isAvailable() ? Optional.of(provider) : Optional.empty();
    }
}
