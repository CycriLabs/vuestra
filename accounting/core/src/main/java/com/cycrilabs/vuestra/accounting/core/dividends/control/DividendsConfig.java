package com.cycrilabs.vuestra.accounting.core.dividends.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.dividends")
public interface DividendsConfig {
    /**
     * Id of the {@link DividendDataProvider} to use, e.g. {@code alpha-vantage}; {@code none}
     * disables dividend data.
     */
    @WithDefault("none")
    String provider();
}
