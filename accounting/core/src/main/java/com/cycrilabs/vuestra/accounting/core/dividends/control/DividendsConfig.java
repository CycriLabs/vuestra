package com.cycrilabs.vuestra.accounting.core.dividends.control;

import com.cycrilabs.vuestra.integrations.dividends.api.boundary.DividendDataProvider;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.dividends")
public interface DividendsConfig {
    /**
     * Id of the {@link DividendDataProvider} to use, e.g. {@code eulerpool}; {@code none}
     * disables dividend data.
     */
    @WithDefault("none")
    String provider();

    /**
     * Number of years after the current one that the dividend forecast covers.
     */
    @WithDefault("1")
    int forecastYears();

    /**
     * Maximum number of days between a booked dividend of a security and an expected payment of
     * the forecast for which the payment counts as received and is left out of the forecast.
     */
    @WithDefault("10")
    int matchDays();
}
