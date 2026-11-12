package com.cycrilabs.vuestra.integrations.dividends.api.boundary;

import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.integrations.dividends.api.entity.DividendEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

/**
 * Source of the dividends of securities, e.g. Alpha Vantage. Implementations are CDI beans
 * identified by their {@link #id()}, by which the caller selects the one to use. They map the
 * data of the provider to a common form; nothing provider specific, e.g. a symbol, leaves them.
 */
public interface DividendDataProvider {
    String id();

    /**
     * Whether the provider is configured to be used, e.g. has an API key; an unavailable provider
     * is treated like a disabled one.
     */
    default boolean isAvailable() {
        return true;
    }

    /**
     * Reads the past and the announced dividends of a security with an ex date on or after the
     * given day; empty if the provider does not know the security.
     *
     * @throws ProviderRateLimitException if the request quota of the provider is exhausted
     * @throws ProviderUnavailableException if the provider cannot be reached or answers with
     *         invalid data
     */
    List<DividendEvent> dividends(InstrumentIdentity identity, LocalDate since);
}
