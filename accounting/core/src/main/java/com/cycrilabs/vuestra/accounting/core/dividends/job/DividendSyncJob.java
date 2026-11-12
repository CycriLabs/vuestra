package com.cycrilabs.vuestra.accounting.core.dividends.job;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendProviders;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendSyncConfig;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendSynchronizer;

import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;

/**
 * Starts the synchronization of the dividends of the held securities on the configured schedule,
 * without a user; nothing happens if dividend data is disabled or the provider is not configured.
 * The result of the last run can be read through the API. The schedule is not clustered: every
 * instance of the application runs it.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DividendSyncJob {
    private final DividendSynchronizer synchronizer;
    private final DividendProviders providers;

    @ActivateRequestContext
    @Scheduled(identity = "dividend-sync",
            cron = "${" + DividendSyncConfig.CRON_PROPERTY + ":"
                    + DividendSyncConfig.DEFAULT_CRON + "}",
            timeZone = "${" + DividendSyncConfig.TIME_ZONE_PROPERTY + ":"
                    + DividendSyncConfig.DEFAULT_TIME_ZONE + "}",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void synchronize() {
        try {
            if (providers.active().isEmpty()) {
                Log.debug("Dividend data is disabled, the dividends are not synchronized");
                return;
            }
            synchronizer.start(DividendSyncTrigger.SCHEDULED, false);
        } catch (final DividendSyncInProgressException e) {
            Log.info("Skipped the scheduled dividend synchronization: " + e.getMessage());
        } catch (final DividendDataUnavailableException e) {
            Log.error("Scheduled dividend synchronization failed: " + e.getMessage());
        }
    }
}
