package com.cycrilabs.vuestra.accounting.core.investments.job;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPriceSyncConfig;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPriceSynchronizer;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProviders;

import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;

/**
 * Starts the synchronization of the prices of the watched securities on the configured schedule,
 * without a user; nothing happens if market data is disabled. The result of the last run can be
 * read through the API. The schedule is not clustered: every instance of the application runs it.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityPriceSyncJob {
    private final SecurityPriceSynchronizer synchronizer;
    private final MarketDataProviders providers;

    @ActivateRequestContext
    @Scheduled(identity = "security-price-sync",
            cron = "${" + SecurityPriceSyncConfig.CRON_PROPERTY + ":"
                    + SecurityPriceSyncConfig.DEFAULT_CRON + "}",
            timeZone = "${" + SecurityPriceSyncConfig.TIME_ZONE_PROPERTY + ":"
                    + SecurityPriceSyncConfig.DEFAULT_TIME_ZONE + "}",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void synchronize() {
        try {
            if (providers.active().isEmpty()) {
                Log.debug("Market data is disabled, the security prices are not synchronized");
                return;
            }
            synchronizer.start(SecurityPriceSyncTrigger.SCHEDULED, null);
        } catch (final SecurityPriceSyncInProgressException e) {
            Log.info("Skipped the scheduled security-price synchronization: " + e.getMessage());
        } catch (final MarketDataUnavailableException e) {
            Log.error("Scheduled security-price synchronization failed: " + e.getMessage());
        }
    }
}
