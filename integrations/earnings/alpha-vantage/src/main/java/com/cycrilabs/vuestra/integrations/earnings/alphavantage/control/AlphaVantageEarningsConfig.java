package com.cycrilabs.vuestra.integrations.earnings.alphavantage.control;

import java.time.Duration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Earnings read from Alpha Vantage; the access to Alpha Vantage, e.g. the API key, is configured
 * with {@code vuestra.integrations.alpha-vantage}.
 */
@ConfigMapping(prefix = "vuestra.integrations.alpha-vantage.earnings")
public interface AlphaVantageEarningsConfig {
    /**
     * Period of the earnings calendar of upcoming announcements: {@code 3month},
     * {@code 6month} or {@code 12month}.
     */
    @WithDefault("3month")
    String horizon();

    /**
     * Time the earnings calendar is kept before it is read again. The calendar covers the whole
     * market and costs one request, while the calendar of a single symbol would cost one request
     * per security.
     */
    @WithDefault("12H")
    Duration calendarRefreshInterval();
}
