package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import java.util.List;
import java.util.Optional;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;

/**
 * Source of market data, e.g. Yahoo Finance. Implementations are CDI beans and are selected by
 * their {@link #id()} with {@code vuestra.accounting.market-data.provider}. They map the data of
 * the provider to the domain, e.g. exchanges to their MIC and ratios to fractions.
 * <p>
 * All methods throw a {@link MarketDataUnavailableException} if the provider cannot be reached.
 */
public interface MarketDataProvider {
    String id();

    List<InstrumentDTO> search(String query, int limit);

    /**
     * Reads an instrument by the symbol a {@link #search} returned; empty if unknown.
     */
    Optional<InstrumentDTO> instrument(String symbol);

    /**
     * Reads the key figures of a security; empty if the provider does not know it. The
     * {@code securityId} of the result is left to the caller.
     */
    Optional<SecurityFundamentalsDTO> fundamentals(InstrumentIdentity identity);

    /**
     * Reads the current price of a security; empty if the provider does not know it or has no
     * price for it.
     */
    Optional<QuoteDTO> quote(InstrumentIdentity identity);

    /**
     * Reads the current price and the key figures of a security, with a single lookup where the
     * provider allows it; by default with {@link #quote} and {@link #fundamentals}.
     */
    default SecurityMarketData marketData(final InstrumentIdentity identity) {
        return new SecurityMarketData(quote(identity).orElse(null),
                fundamentals(identity).orElse(null));
    }
}
