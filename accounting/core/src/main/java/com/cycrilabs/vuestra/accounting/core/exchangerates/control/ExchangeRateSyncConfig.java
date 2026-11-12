package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.util.Optional;
import java.util.Set;

import com.cycrilabs.vuestra.integrations.exchangerates.api.boundary.ExchangeRateProvider;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.exchange-rates.sync")
public interface ExchangeRateSyncConfig {
    String CRON_PROPERTY = "vuestra.accounting.exchange-rates.sync.cron";
    String TIME_ZONE_PROPERTY = "vuestra.accounting.exchange-rates.sync.time-zone";
    /**
     * Working days at 17:00, after the ECB published the reference rates of the day.
     */
    String DEFAULT_CRON = "0 0 17 ? * MON-FRI";
    String DEFAULT_TIME_ZONE = "Europe/Berlin";

    /**
     * Id of the {@link ExchangeRateProvider} to use, e.g. {@code frankfurter}; {@code none}
     * disables the synchronization.
     */
    @WithDefault("frankfurter")
    String provider();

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
     * Currency of one unit of every synchronized rate (ISO 4217 code); defaults to
     * {@code vuestra.accounting.reporting.currency}.
     */
    Optional<String> baseCurrency();

    /**
     * Currencies to synchronize rates for (ISO 4217 codes); defaults to the currencies of all
     * accounts and securities. The base currency is ignored.
     */
    Optional<Set<String>> currencies();

    /**
     * Number of days before today that a synchronization covers if no start date is given; runs
     * that failed are repeated within this window.
     */
    @WithDefault("7")
    int lookBackDays();

    /**
     * Number of weekdays the latest rates of the provider may be older than the end of a
     * synchronized range, or today if that is earlier, before the data of the provider is
     * considered stale and the run fails. The ECB publishes no rates on TARGET holidays (at most
     * two weekdays in a row) and the rates of a day only at about 16:00 CET.
     */
    @WithDefault("3")
    int maxPublicationGapWeekdays();
}
