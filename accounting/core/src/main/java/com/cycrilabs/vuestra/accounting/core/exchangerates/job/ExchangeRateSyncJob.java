package com.cycrilabs.vuestra.accounting.core.exchangerates.job;

import java.time.LocalDate;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProviders;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateSyncConfig;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateSynchronizer;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateValidator;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;

import io.quarkus.logging.Log;

/**
 * Batch job that synchronizes the exchange rates of a date range, by default the look-back window
 * up to today. Scheduled executions do nothing while the synchronization is disabled. The default
 * schedule comes from the configured cron expression and time zone.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRateSyncJob implements BatchJob {
    public static final String JOB_NAME = "exchange-rate-sync";
    public static final String START_DATE = "startDate";
    public static final String END_DATE = "endDate";

    private final ExchangeRateSynchronizer synchronizer;
    private final ExchangeRateProviders providers;
    private final ExchangeRateSyncConfig config;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(JOB_NAME)
                .displayName("Exchange-rate synchronization")
                .description("Reads the exchange rates of the currencies in use from the "
                        + "configured provider and stores them.")
                .parameter(BatchJobParameterDefinition.builder()
                        .name(START_DATE)
                        .label("Start date")
                        .description("First day; by default the configured look-back window "
                                + "before the end date.")
                        .type(BatchJobParameterType.DATE)
                        .schedulable(false)
                        .build())
                .parameter(BatchJobParameterDefinition.builder()
                        .name(END_DATE)
                        .label("End date")
                        .description("Last day; by default today.")
                        .type(BatchJobParameterType.DATE)
                        .schedulable(false)
                        .build())
                .defaultSchedule(BatchJobDefaultSchedule.of(config.cron(),
                        ExchangeRateSyncConfig.DEFAULT_CRON, config.timeZone()))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        if (scheduled && providers.active().isEmpty()) {
            Log.debug("The exchange-rate synchronization is disabled");
            return;
        }
        final LocalDate today = LocalDate.now();
        final LocalDate endDate = context.parameters().getDate(END_DATE).orElse(today);
        final LocalDate startDate = context.parameters()
                .getDate(START_DATE)
                .orElseGet(() -> synchronizer.defaultStartDate(endDate));
        try {
            ExchangeRateValidator.validateSyncRange(startDate, endDate, today);
        } catch (final RuntimeException e) {
            synchronizer.release(e.getMessage());
            throw e;
        }

        final ExchangeRateSyncDTO result = synchronizer.run(scheduled
                                                            ? ExchangeRateSyncTrigger.SCHEDULED
                                                            : ExchangeRateSyncTrigger.MANUAL,
                startDate, endDate);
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
