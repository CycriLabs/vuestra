package com.cycrilabs.vuestra.integrations.marketdata.api.boundary;

import java.util.List;
import java.util.Optional;

import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Instrument;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Quote;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.SecurityMarketData;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

/**
 * Source of market data, e.g. Yahoo Finance. Implementations are CDI beans identified by their
 * {@link #id()}, by which the caller selects the one to use. They map the data of the provider to
 * a common form, e.g. exchanges to their MIC and ratios to fractions.
 * <p>
 * All methods throw a {@link ProviderUnavailableException} if the provider cannot be reached and
 * a {@link ProviderRateLimitException} if it limits the request rate.
 */
public interface MarketDataProvider {
    String id();

    List<Instrument> search(String query, int limit);

    /**
     * Reads an instrument by the symbol a {@link #search} returned; empty if unknown.
     */
    Optional<Instrument> instrument(String symbol);

    /**
     * Reads the key figures of a security; empty if the provider does not know it.
     */
    Optional<SecurityFundamentals> fundamentals(InstrumentIdentity identity);

    /**
     * Reads the current price of a security; empty if the provider does not know it or has no
     * price for it.
     */
    Optional<Quote> quote(InstrumentIdentity identity);

    /**
     * Reads the current price and the key figures of a security, with a single lookup where the
     * provider allows it; by default with {@link #quote} and {@link #fundamentals}.
     */
    default SecurityMarketData marketData(final InstrumentIdentity identity) {
        return new SecurityMarketData(quote(identity).orElse(null),
                fundamentals(identity).orElse(null));
    }
}
