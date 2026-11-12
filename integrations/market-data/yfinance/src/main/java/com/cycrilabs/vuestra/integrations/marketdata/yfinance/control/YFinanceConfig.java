package com.cycrilabs.vuestra.integrations.marketdata.yfinance.control;

import java.time.Duration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.integrations.yfinance")
public interface YFinanceConfig {
    /**
     * Base URL of the Yahoo Finance API.
     */
    @WithDefault("https://query2.finance.yahoo.com")
    String apiUrl();

    /**
     * URL that sets the session cookie a crumb is issued for.
     */
    @WithDefault("https://fc.yahoo.com")
    String cookieUrl();

    @WithDefault("15S")
    Duration timeout();
}
