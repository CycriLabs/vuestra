package com.cycrilabs.vuestra.accounting.core.earnings.job;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsProviders;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsSyncConfig;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsSynchronizer;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;

import io.quarkus.logging.Log;

/**
 * Batch job that synchronizes the earnings of the watched and held securities. Scheduled
 * executions do nothing while earnings data is disabled. The default schedule comes from the
 * configured cron expression and time zone.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class EarningsSyncJob implements BatchJob {
    public static final String JOB_NAME = "earnings-sync";
    public static final String FORCE = "force";

    private final EarningsSynchronizer synchronizer;
    private final EarningsProviders providers;
    private final EarningsSyncConfig config;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(JOB_NAME)
                .displayName("Earnings synchronization")
                .description("Reads the earnings of the watched and held securities from the "
                        + "configured earnings data provider and stores them.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(FORCE)
                        .label("Force")
                        .description("Also synchronizes the securities synchronized within the "
                                + "refresh interval.")
                        .type(BatchJobParameterType.BOOLEAN)
                        .defaultValue("false")
                        .build())
                .defaultSchedule(BatchJobDefaultSchedule.of(config.cron(),
                        EarningsSyncConfig.DEFAULT_CRON, config.timeZone()))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        if (scheduled && providers.active().isEmpty()) {
            Log.debug("Earnings data is disabled, the earnings are not synchronized");
            return;
        }
        final boolean force = context.parameters().getBoolean(FORCE).orElse(Boolean.FALSE)
                .booleanValue();
        final EarningsSyncDTO result = synchronizer.run(scheduled
                                              ? EarningsSyncTrigger.SCHEDULED
                                              : EarningsSyncTrigger.MANUAL, force);
        context.addFetched(result.getSecurities());
        context.addProcessed(result.getSucceeded());
        context.addSkipped(result.getSkipped());
        for (final EarningsSyncFailureDTO failure : result.getFailures()) {
            context.addFailed("security " + failure.getTicker(), failure.getMessage());
        }
        // the result keeps only the first failures
        context.addFailed(Math.max(0, result.getFailed() - result.getFailures().size()));
        if (result.getStatus() == EarningsSyncStatus.FAILED) {
            throw new IllegalStateException("The earnings synchronization failed"
                    + (result.getError() == null ? "" : ": " + result.getError()));
        }
    }
}
