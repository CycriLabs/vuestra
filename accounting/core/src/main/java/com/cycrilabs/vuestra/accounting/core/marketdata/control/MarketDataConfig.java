package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import java.time.Duration;

import com.cycrilabs.vuestra.integrations.marketdata.api.boundary.MarketDataProvider;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.market-data")
public interface MarketDataConfig {
    /**
     * Id of the {@link MarketDataProvider} to use, e.g. {@code yfinance}; {@code none} disables
     * market data.
     */
    @WithDefault("yfinance")
    String provider();

    /**
     * Maximum number of instruments returned by a search.
     */
    @WithDefault("10")
    int searchLimit();

    /**
     * Maximum age of the stored key figures of a security that are served without reading them
     * from the provider again.
     */
    @WithDefault("12H")
    Duration fundamentalsMaxAge();
}
