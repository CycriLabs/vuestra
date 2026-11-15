package com.cycrilabs.vuestra.accounting.core.earnings.job;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsProviders;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsSyncConfig;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsSynchronizer;

import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;

/**
 * Starts the synchronization of the earnings of the watched and held securities on the configured
 * schedule, without a user; nothing happens if earnings data is disabled or the provider is not
 * configured. The result of the last run can be read through the API. The schedule is not
 * clustered: every instance of the application runs it.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class EarningsSyncJob {
    private final EarningsSynchronizer synchronizer;
    private final EarningsProviders providers;

    @ActivateRequestContext
    @Scheduled(identity = "earnings-sync",
            cron = "${" + EarningsSyncConfig.CRON_PROPERTY + ":"
                    + EarningsSyncConfig.DEFAULT_CRON + "}",
            timeZone = "${" + EarningsSyncConfig.TIME_ZONE_PROPERTY + ":"
                    + EarningsSyncConfig.DEFAULT_TIME_ZONE + "}",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void synchronize() {
        try {
            if (providers.active().isEmpty()) {
                Log.debug("Earnings data is disabled, the earnings are not synchronized");
                return;
            }
            synchronizer.start(EarningsSyncTrigger.SCHEDULED, false);
        } catch (final EarningsSyncInProgressException e) {
            Log.info("Skipped the scheduled earnings synchronization: " + e.getMessage());
        } catch (final EarningsDataUnavailableException e) {
            Log.error("Scheduled earnings synchronization failed: " + e.getMessage());
        }
    }
}
