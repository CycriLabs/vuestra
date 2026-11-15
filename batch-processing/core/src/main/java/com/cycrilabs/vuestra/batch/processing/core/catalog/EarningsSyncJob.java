package com.cycrilabs.vuestra.batch.processing.core.catalog;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.EarningsSync;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;

import io.quarkus.logging.Log;

/**
 * Synchronizes the earnings of the watched and held securities through the synchronization of accounting. Scheduled executions do
 * nothing while earnings data is disabled.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class EarningsSyncJob implements BatchJob {
    static final String DEFAULT_CRON = "0 30 6 * * ?";

    private final EarningsSyncService service;
    private final CatalogJobSchedules schedules;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(EarningsSync.JOB_NAME)
                .displayName("Earnings synchronization")
                .description("Reads the earnings of the watched and held securities from the "
                        + "configured earnings data provider and stores them.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(EarningsSync.FORCE)
                        .label("Force")
                        .description("Also synchronizes the securities synchronized within the "
                                + "refresh interval.")
                        .type(BatchJobParameterType.BOOLEAN)
                        .defaultValue("false")
                        .build())
                .defaultSchedule(schedules.defaultSchedule(EarningsSync.JOB_NAME,
                        DEFAULT_CRON, "Europe/Berlin"))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        final SyncEarningsDTO payload = new SyncEarningsDTO();
        payload.setTrigger(scheduled ? EarningsSyncTrigger.SCHEDULED : EarningsSyncTrigger.MANUAL);
        payload.setForce(context.parameters().getBoolean(EarningsSync.FORCE).orElse(Boolean.FALSE)
                .booleanValue());
        final EarningsSyncDTO result;
        try {
            result = service.synchronize(payload);
        } catch (final EarningsDataUnavailableException e) {
            if (scheduled) {
                Log.debug("Earnings data is disabled, the earnings are not synchronized");
                return;
            }
            throw e;
        }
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
