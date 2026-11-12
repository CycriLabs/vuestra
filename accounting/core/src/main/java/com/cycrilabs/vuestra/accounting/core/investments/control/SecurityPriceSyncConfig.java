package com.cycrilabs.vuestra.accounting.core.investments.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Schedule of the security-price synchronization; the provider is the market-data provider, see
 * {@code vuestra.accounting.market-data.provider}.
 */
@ConfigMapping(prefix = "vuestra.accounting.securities.prices.sync")
public interface SecurityPriceSyncConfig {
    /**
     * Working days at 22:30, after the close of the European and the US exchanges.
     */
    String DEFAULT_CRON = "0 30 22 ? * MON-FRI";
    String DEFAULT_TIME_ZONE = "Europe/Berlin";

    /**
     * Quartz cron expression of the default schedule of the batch job, created once at its first
     * start; {@code off} creates it disabled.
     */
    @WithDefault(DEFAULT_CRON)
    String cron();

    /**
     * Time zone of the {@link #cron()} expression.
     */
    @WithDefault(DEFAULT_TIME_ZONE)
    String timeZone();
}
