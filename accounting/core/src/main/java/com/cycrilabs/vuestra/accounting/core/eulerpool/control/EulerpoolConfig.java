package com.cycrilabs.vuestra.accounting.core.eulerpool.control;

import java.time.Duration;
import java.util.Optional;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Access to Eulerpool, shared by all data read from it, e.g. dividends.
 */
@ConfigMapping(prefix = "vuestra.accounting.eulerpool")
public interface EulerpoolConfig {
    /**
     * Base URL of the Eulerpool API.
     */
    @WithDefault("https://api.eulerpool.com")
    String url();

    /**
     * API key of Eulerpool; it is only used by the backend. Nothing is read from Eulerpool
     * without a key.
     */
    Optional<String> apiKey();

    /**
     * Timeout of a request to Eulerpool.
     */
    @WithDefault("15S")
    Duration timeout();
}
