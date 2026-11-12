package com.cycrilabs.vuestra.accounting.core.exchangerates.job;

import java.time.LocalDate;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProviders;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateSyncConfig;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateSynchronizer;

import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;

/**
 * Starts the synchronization of the exchange rates of the look-back window on the configured
 * schedule, without a user. The result of the last run can be read through the API. The schedule
 * is not clustered: every instance of the application runs it.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRateSyncJob {
    private final ExchangeRateSynchronizer synchronizer;
    private final ExchangeRateProviders providers;

    @ActivateRequestContext
    @Scheduled(identity = "exchange-rate-sync",
            cron = "${" + ExchangeRateSyncConfig.CRON_PROPERTY + ":"
                    + ExchangeRateSyncConfig.DEFAULT_CRON + "}",
            timeZone = "${" + ExchangeRateSyncConfig.TIME_ZONE_PROPERTY + ":"
                    + ExchangeRateSyncConfig.DEFAULT_TIME_ZONE + "}",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void synchronize() {
        try {
            if (providers.active().isEmpty()) {
                Log.debug("The exchange-rate synchronization is disabled");
                return;
            }
            final LocalDate today = LocalDate.now();
            synchronizer.start(ExchangeRateSyncTrigger.SCHEDULED,
                    synchronizer.defaultStartDate(today), today);
        } catch (final ExchangeRateSyncInProgressException e) {
            Log.info("Skipped the scheduled exchange-rate synchronization: " + e.getMessage());
        } catch (final ExchangeRateSyncUnavailableException e) {
            Log.error("Scheduled exchange-rate synchronization failed: " + e.getMessage());
        }
    }
}
