package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.time.Duration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Earnings synchronization; the provider is the earnings data provider, see
 * {@code vuestra.accounting.earnings.provider}.
 */
@ConfigMapping(prefix = "vuestra.accounting.earnings.sync")
public interface EarningsSyncConfig {
    String CRON_PROPERTY = "vuestra.accounting.earnings.sync.cron";
    String TIME_ZONE_PROPERTY = "vuestra.accounting.earnings.sync.time-zone";
    /**
     * Daily at 06:30, after the dividends; announcement dates are published weeks ahead and
     * reported earnings are read the day after, so a daily run is enough.
     */
    String DEFAULT_CRON = "0 30 6 * * ?";
    String DEFAULT_TIME_ZONE = "Europe/Berlin";

    /**
     * Quartz cron expression of the scheduled synchronization; {@code off} disables only the
     * schedule, a synchronization can still be started through the API.
     */
    @WithDefault(DEFAULT_CRON)
    String cron();

    /**
     * Time zone of the {@link #cron()} expression.
     */
    @WithDefault(DEFAULT_TIME_ZONE)
    String timeZone();

    /**
     * Minimum age of the last successful synchronization of a security before its earnings are
     * read again; younger ones are skipped unless a run is forced. Limits the requests to the
     * provider, which allows few per day.
     */
    @WithDefault("1D")
    Duration refreshInterval();

    /**
     * Number of years before the current one whose earnings are read; with the default of 3, a
     * run in 2026 reads the earnings since 2023-01-01.
     */
    @WithDefault("3")
    int historyYears();
}
