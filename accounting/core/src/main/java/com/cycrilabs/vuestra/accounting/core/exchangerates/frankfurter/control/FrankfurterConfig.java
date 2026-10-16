package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.control;

import java.time.Duration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.exchange-rates.sync.frankfurter")
public interface FrankfurterConfig {
    /**
     * Base URL of the Frankfurter API, the public instance or a self-hosted one.
     */
    @WithDefault("https://api.frankfurter.dev/v1")
    String url();

    @WithDefault("15S")
    Duration timeout();
}
