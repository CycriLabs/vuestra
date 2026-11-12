package com.cycrilabs.vuestra.integrations.earnings.api.boundary;

import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.integrations.earnings.api.entity.EarningsEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

/**
 * Source of the earnings announcements of securities, e.g. Eulerpool. Implementations are CDI
 * beans identified by their {@link #id()}, by which the caller selects the one to use. They map
 * the data of the provider to a common form; nothing provider specific, e.g. a symbol, leaves
 * them.
 */
public interface EarningsDataProvider {
    String id();

    /**
     * Whether the provider is configured to be used, e.g. has an API key; an unavailable provider
     * is treated like a disabled one.
     */
    default boolean isAvailable() {
        return true;
    }

    /**
     * Reads the quarterly earnings of a security announced on or after the given day: the
     * reported ones with their estimates and the upcoming ones the provider knows. Empty if the
     * provider does not know the security.
     *
     * @throws ProviderRateLimitException if the request quota of the provider is exhausted
     * @throws ProviderUnavailableException if the provider cannot be reached or answers with
     *         invalid data
     */
    List<EarningsEvent> earnings(InstrumentIdentity identity, LocalDate since);
}
