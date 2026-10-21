package com.cycrilabs.vuestra.accounting.core.investments.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Schedule of the security-price synchronization; the provider is the market-data provider, see
 * {@code vuestra.accounting.market-data.provider}.
 */
@ConfigMapping(prefix = "vuestra.accounting.securities.prices.sync")
public interface SecurityPriceSyncConfig {
    String CRON_PROPERTY = "vuestra.accounting.securities.prices.sync.cron";
    String TIME_ZONE_PROPERTY = "vuestra.accounting.securities.prices.sync.time-zone";
    /**
     * Working days at 22:30, after the close of the European and the US exchanges.
     */
    String DEFAULT_CRON = "0 30 22 ? * MON-FRI";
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
}
