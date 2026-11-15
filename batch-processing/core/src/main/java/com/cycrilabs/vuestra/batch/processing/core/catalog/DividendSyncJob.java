package com.cycrilabs.vuestra.batch.processing.core.catalog;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncStatus;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.DividendSync;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;

import io.quarkus.logging.Log;

/**
 * Synchronizes the dividends of the held securities through the synchronization of accounting. Scheduled executions do
 * nothing while dividend data is disabled.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DividendSyncJob implements BatchJob {
    static final String DEFAULT_CRON = "0 0 6 * * ?";

    private final DividendSyncService service;
    private final CatalogJobSchedules schedules;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(DividendSync.JOB_NAME)
                .displayName("Dividend synchronization")
                .description("Reads the dividends of the held securities from the "
                        + "configured dividend data provider and stores them.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(DividendSync.FORCE)
                        .label("Force")
                        .description("Also synchronizes the securities synchronized within the "
                                + "refresh interval.")
                        .type(BatchJobParameterType.BOOLEAN)
                        .defaultValue("false")
                        .build())
                .defaultSchedule(schedules.defaultSchedule(DividendSync.JOB_NAME,
                        DEFAULT_CRON, "Europe/Berlin"))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        final SyncDividendsDTO payload = new SyncDividendsDTO();
        payload.setTrigger(scheduled ? DividendSyncTrigger.SCHEDULED : DividendSyncTrigger.MANUAL);
        payload.setForce(context.parameters().getBoolean(DividendSync.FORCE).orElse(Boolean.FALSE)
                .booleanValue());
        final DividendSyncDTO result;
        try {
            result = service.synchronize(payload);
        } catch (final DividendDataUnavailableException e) {
            if (scheduled) {
                Log.debug("Dividend data is disabled, the dividends are not synchronized");
                return;
            }
            throw e;
        }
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
