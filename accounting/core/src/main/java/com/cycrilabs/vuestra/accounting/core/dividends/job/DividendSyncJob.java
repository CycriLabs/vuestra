package com.cycrilabs.vuestra.accounting.core.dividends.job;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncStatus;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendProviders;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendSyncConfig;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendSynchronizer;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;

import io.quarkus.logging.Log;

/**
 * Batch job that synchronizes the dividends of the held securities. Scheduled executions do
 * nothing while dividend data is disabled. The default schedule comes from the configured cron
 * expression and time zone.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DividendSyncJob implements BatchJob {
    public static final String JOB_NAME = "dividend-sync";
    public static final String FORCE = "force";

    private final DividendSynchronizer synchronizer;
    private final DividendProviders providers;
    private final DividendSyncConfig config;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(JOB_NAME)
                .displayName("Dividend synchronization")
                .description("Reads the dividends of the held securities from the configured "
                        + "dividend data provider and stores them.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(FORCE)
                        .label("Force")
                        .description("Also synchronizes the securities synchronized within the "
                                + "refresh interval.")
                        .type(BatchJobParameterType.BOOLEAN)
                        .defaultValue("false")
                        .build())
                .defaultSchedule(BatchJobDefaultSchedule.of(config.cron(),
                        DividendSyncConfig.DEFAULT_CRON, config.timeZone()))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        if (scheduled && providers.active().isEmpty()) {
            Log.debug("Dividend data is disabled, the dividends are not synchronized");
            return;
        }
        final boolean force = context.parameters().getBoolean(FORCE).orElse(Boolean.FALSE)
                .booleanValue();
        final DividendSyncDTO result = synchronizer.run(scheduled
                                              ? DividendSyncTrigger.SCHEDULED
                                              : DividendSyncTrigger.MANUAL, force);
        context.addFetched(result.getSecurities());
        context.addProcessed(result.getSucceeded());
        context.addSkipped(result.getSkipped());
        for (final DividendSyncFailureDTO failure : result.getFailures()) {
            context.addFailed("security " + failure.getTicker(), failure.getMessage());
        }
        // the result keeps only the first failures
        context.addFailed(Math.max(0, result.getFailed() - result.getFailures().size()));
        if (result.getStatus() == DividendSyncStatus.FAILED) {
            throw new IllegalStateException("The dividend synchronization failed"
                    + (result.getError() == null ? "" : ": " + result.getError()));
        }
    }
}
