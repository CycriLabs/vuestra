package com.cycrilabs.vuestra.batch.processing.core.catalog;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.ExchangeRateSync;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;

import io.quarkus.logging.Log;

/**
 * Synchronizes the exchange rates of a date range through the synchronization of accounting.
 * Scheduled executions do nothing while the synchronization is disabled.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRateSyncJob implements BatchJob {
    /**
     * Working days at 17:00, after the ECB published the reference rates of the day.
     */
    static final String DEFAULT_CRON = "0 0 17 ? * MON-FRI";

    private final ExchangeRateSyncService service;
    private final CatalogJobSchedules schedules;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(ExchangeRateSync.JOB_NAME)
                .displayName("Exchange-rate synchronization")
                .description("Reads the exchange rates of the currencies in use from the "
                        + "configured provider and stores them.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(ExchangeRateSync.START_DATE)
                        .label("Start date")
                        .description("First day; by default the configured look-back window "
                                + "before the end date.")
                        .type(BatchJobParameterType.DATE)
                        .schedulable(false)
                        .build())
                .parameter(BatchJobParameterDefinition.builder()
                        .name(ExchangeRateSync.END_DATE)
                        .label("End date")
                        .description("Last day; by default today.")
                        .type(BatchJobParameterType.DATE)
                        .schedulable(false)
                        .build())
                .defaultSchedule(schedules.defaultSchedule(ExchangeRateSync.JOB_NAME,
                        DEFAULT_CRON, "Europe/Berlin"))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        final SyncExchangeRatesDTO payload = new SyncExchangeRatesDTO();
        payload.setTrigger(scheduled
                           ? ExchangeRateSyncTrigger.SCHEDULED
                           : ExchangeRateSyncTrigger.MANUAL);
        payload.setStartDate(context.parameters().getDate(ExchangeRateSync.START_DATE)
                .orElse(null));
        payload.setEndDate(context.parameters().getDate(ExchangeRateSync.END_DATE).orElse(null));
        final ExchangeRateSyncDTO result;
        try {
            result = service.synchronize(payload);
        } catch (final ExchangeRateSyncUnavailableException e) {
            if (scheduled) {
                Log.debug("The exchange-rate synchronization is disabled");
                return;
            }
            throw e;
        }
        context.addFetched(result.getRetrieved());
        context.addProcessed((long) result.getCreated() + result.getUpdated());
        context.addSkipped(result.getSkipped());
        for (final String error : result.getErrors()) {
            final int separator = error.indexOf(": ");
            if (separator > 0) {
                context.addFailed(error.substring(0, separator), error.substring(separator + 2));
            } else {
                context.addFailed("exchange rates", error);
            }
        }
        if (result.getStatus() == ExchangeRateSyncStatus.FAILED) {
            throw new IllegalStateException("The exchange-rate synchronization failed: "
                    + String.join("; ", result.getErrors()));
        }
    }
}
