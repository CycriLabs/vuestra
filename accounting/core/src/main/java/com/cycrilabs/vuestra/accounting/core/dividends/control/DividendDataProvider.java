package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendRateLimitException;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Source of the dividends of securities, e.g. Alpha Vantage. Implementations are CDI beans and are
 * selected by their {@link #id()} with {@code vuestra.accounting.dividends.provider}. They map the
 * data of the provider to the domain; nothing provider specific, e.g. a symbol, leaves them.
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
     * given day; empty if the provider does not know the security. The {@code securityId} of the
     * events is left to the caller.
     *
     * @throws DividendRateLimitException if the request quota of the provider is exhausted
     * @throws DividendDataUnavailableException if the provider cannot be reached or answers with
     *         invalid data
     */
    List<DividendEventDTO> dividends(InstrumentIdentity identity, LocalDate since);
}
