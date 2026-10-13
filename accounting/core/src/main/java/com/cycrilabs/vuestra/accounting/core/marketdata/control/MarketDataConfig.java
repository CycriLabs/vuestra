package com.cycrilabs.vuestra.accounting.core.marketdata.control;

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
}
