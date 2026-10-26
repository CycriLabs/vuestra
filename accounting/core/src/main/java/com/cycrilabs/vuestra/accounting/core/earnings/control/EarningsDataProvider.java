package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsRateLimitException;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Source of the earnings announcements of securities, e.g. Eulerpool. Implementations are CDI
 * beans and are selected by their {@link #id()} with {@code vuestra.accounting.earnings.provider}.
 * They map the data of the provider to the domain; nothing provider specific, e.g. a symbol,
 * leaves them.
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
     * provider does not know the security. The {@code securityId} of the events is left to the
     * caller.
     *
     * @throws EarningsRateLimitException if the request quota of the provider is exhausted
     * @throws EarningsDataUnavailableException if the provider cannot be reached or answers with
     *         invalid data
     */
    List<EarningsEventDTO> earnings(InstrumentIdentity identity, LocalDate since);
}
