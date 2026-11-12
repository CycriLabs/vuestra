package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.util.Optional;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.integrations.earnings.api.boundary.EarningsDataProvider;

/**
 * Selects the configured {@link EarningsDataProvider}.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class EarningsProviders {
    static final String NONE = "none";

    private final EarningsConfig config;
    private final Instance<EarningsDataProvider> providers;

    /**
     * The configured provider; empty if earnings data is disabled or the provider is not
     * {@link EarningsDataProvider#isAvailable() available}.
     *
     * @throws EarningsDataUnavailableException if no provider has the configured id
     */
    public Optional<EarningsDataProvider> active() {
        return select(config.provider(), providers.stream());
    }

    /**
     * The configured provider.
     *
     * @throws EarningsDataUnavailableException if earnings data is disabled, the provider is not
     *         available or unknown
     */
    public EarningsDataProvider require() {
        final String id = config.provider();
        return active().orElseThrow(() -> new EarningsDataUnavailableException(NONE.equals(id)
                ? "Earnings data is disabled"
                : "The earnings data provider " + id + " is not configured"));
    }

    /**
     * The provider of the id among the providers; empty for {@code none} or if the provider is
     * not available.
     *
     * @throws EarningsDataUnavailableException if no provider has the id
     */
    static Optional<EarningsDataProvider> select(final String id,
            final Stream<EarningsDataProvider> providers) {
        if (NONE.equals(id)) {
            return Optional.empty();
        }
        final EarningsDataProvider provider = providers
                .filter(candidate -> candidate.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new EarningsDataUnavailableException(
                        "Unknown earnings data provider " + id));
        return provider.isAvailable() ? Optional.of(provider) : Optional.empty();
    }
}
