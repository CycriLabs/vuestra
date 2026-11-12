package com.cycrilabs.vuestra.integrations.clients.alphavantage.control;

import java.time.Duration;
import java.util.Optional;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Access to Alpha Vantage, shared by all data read from it, e.g. dividends.
 */
@ConfigMapping(prefix = "vuestra.integrations.alpha-vantage")
public interface AlphaVantageConfig {
    /**
     * URL of the query endpoint of Alpha Vantage.
     */
    @WithDefault("https://www.alphavantage.co/query")
    String url();

    /**
     * API key of Alpha Vantage; it is only used by the backend. Nothing is read from Alpha
     * Vantage without a key.
     */
    Optional<String> apiKey();

    /**
     * Timeout of a request to Alpha Vantage.
     */
    @WithDefault("15S")
    Duration timeout();
}
