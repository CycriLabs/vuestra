package com.cycrilabs.vuestra.accounting.core.investments.job;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProviders;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPriceSyncConfig;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPriceSynchronizer;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;

import io.quarkus.logging.Log;

/**
 * Batch job that synchronizes the prices of the watched securities, or of the given ones.
 * Scheduled executions do nothing while market data is disabled. The default schedule comes from
 * the configured cron expression and time zone.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityPriceSyncJob implements BatchJob {
    public static final String JOB_NAME = "security-price-sync";
    public static final String SECURITY_IDS = "securityIds";
    private static final String UUID_PATTERN =
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";
    private static final String UUIDS_PATTERN =
            UUID_PATTERN + "(\\s*,\\s*" + UUID_PATTERN + ")*";

    private final SecurityPriceSynchronizer synchronizer;
    private final MarketDataProviders providers;
    private final SecurityPriceSyncConfig config;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(JOB_NAME)
                .displayName("Security-price synchronization")
                .description("Reads the quotes of the watched securities from the configured "
                        + "market-data provider and stores them as prices.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(SECURITY_IDS)
                        .label("Securities")
                        .description("Comma-separated ids of the securities to synchronize; by "
                                + "default all watched securities.")
                        .type(BatchJobParameterType.STRING)
                        .pattern(UUIDS_PATTERN)
                        .build())
                .defaultSchedule(BatchJobDefaultSchedule.of(config.cron(),
                        SecurityPriceSyncConfig.DEFAULT_CRON, config.timeZone()))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        if (scheduled && providers.active().isEmpty()) {
            Log.debug("Market data is disabled, the security prices are not synchronized");
            return;
        }
        final List<UUID> securityIds = context.parameters()
                .getString(SECURITY_IDS)
                .map(ids -> Arrays.stream(ids.split(","))
                        .map(String::strip)
                        .map(UUID::fromString)
                        .toList())
                .orElse(null);
        final SecurityPriceSyncDTO result = synchronizer.run(scheduled
                                              ? SecurityPriceSyncTrigger.SCHEDULED
                                              : SecurityPriceSyncTrigger.MANUAL, securityIds);
        context.addFetched(result.getSecurities());
        context.addProcessed(result.getSucceeded());
        for (final SecurityPriceSyncFailureDTO failure : result.getFailures()) {
            context.addFailed("security " + failure.getTicker(), failure.getMessage());
        }
        // the result keeps only the first failures
        context.addFailed(Math.max(0, result.getFailed() - result.getFailures().size()));
        if (result.getStatus() == SecurityPriceSyncStatus.FAILED) {
            throw new IllegalStateException("The security-price synchronization failed"
                    + (result.getError() == null ? "" : ": " + result.getError()));
        }
    }
}
