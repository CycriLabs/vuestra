package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncStatus;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchJobAlreadyRunningException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * The accounting synchronizations as batch jobs: a manual synchronization starts the batch job of
 * batch-processing, which calls the synchronization of accounting. Neither knows the other, so
 * the status of a synchronization is composed here: from the start of its batch job until
 * accounting reports the run, the run is reported as running, so that clients follow it without
 * a gap.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class AccountingSyncJobs {
    private final BatchExecutionsService executions;
    private final RequestExecutionContext requestExecutionContext;

    /**
     * Lets accounting validate a synchronization request without running it, by calling its
     * synchronization in validate-only mode.
     *
     * @param synchronization the call of the synchronization of accounting
     */
    public void validate(final Runnable synchronization) {
        final boolean validateOnly = requestExecutionContext.isValidateOnly();
        requestExecutionContext.setValidateOnly(true);
        try {
            synchronization.run();
        } finally {
            requestExecutionContext.setValidateOnly(validateOnly);
        }
    }

    /**
     * Starts the batch job as the current user.
     *
     * @param inProgress the exception to throw if the job is running
     * @return the started execution
     */
    public BatchExecutionDTO start(final String jobName, final Map<String, Object> parameters,
            final Supplier<? extends RuntimeException> inProgress) {
        try {
            return executions.start(jobName, request(parameters));
        } catch (final BatchJobAlreadyRunningException e) {
            throw inProgress.get();
        } catch (final DataNotFoundException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * The running execution of the batch job whose run accounting does not report yet, i.e. the
     * last run reported by accounting is not running and started before the execution.
     *
     * @param lastStartedAt start of the last run reported by accounting; {@code null} if none
     * @param lastRunning whether that run is running
     */
    public Optional<BatchExecutionDTO> pending(final String jobName,
            final LocalDateTime lastStartedAt, final boolean lastRunning) {
        if (lastRunning) {
            return Optional.empty();
        }
        return executions.readRunning(jobName)
                .stream()
                .findFirst()
                .filter(execution -> lastStartedAt == null
                        || lastStartedAt.isBefore(startedAt(execution)));
    }

    /**
     * Reads the last run reported by accounting.
     *
     * @return {@code null} if there was none
     */
    public static <T> T last(final Read<T> read) {
        try {
            return read.read();
        } catch (final DataNotFoundException e) {
            return null;
        }
    }

    public static SecurityPriceSyncDTO pendingPriceSync(final BatchExecutionDTO execution,
            final SecurityPriceSyncDTO last) {
        final SecurityPriceSyncDTO run = new SecurityPriceSyncDTO();
        run.setStatus(SecurityPriceSyncStatus.RUNNING);
        run.setTrigger(scheduled(execution)
                       ? SecurityPriceSyncTrigger.SCHEDULED
                       : SecurityPriceSyncTrigger.MANUAL);
        run.setStartedAt(startedAt(execution));
        if (last != null) {
            run.setProvider(last.getProvider());
            run.setLastSuccessAt(last.getLastSuccessAt());
        }
        return run;
    }

    /**
     * @param request the dates of a manual run; {@code null} for the default range
     */
    public static ExchangeRateSyncDTO pendingExchangeRateSync(final BatchExecutionDTO execution,
            final ExchangeRateSyncDTO last, final SyncExchangeRatesDTO request) {
        final ExchangeRateSyncDTO run = new ExchangeRateSyncDTO();
        run.setStatus(ExchangeRateSyncStatus.RUNNING);
        run.setTrigger(scheduled(execution)
                       ? ExchangeRateSyncTrigger.SCHEDULED
                       : ExchangeRateSyncTrigger.MANUAL);
        run.setStartedAt(startedAt(execution));
        final LocalDate endDate = request == null || request.getEndDate() == null
                                  ? LocalDate.now()
                                  : request.getEndDate();
        run.setEndDate(endDate);
        // accounting resolves the default start; the window of the last run is the best guess
        run.setStartDate(request != null && request.getStartDate() != null
                         ? request.getStartDate()
                         : last == null
                           ? endDate
                           : endDate.minusDays(ChronoUnit.DAYS.between(last.getStartDate(),
                                   last.getEndDate())));
        if (last != null) {
            run.setProvider(last.getProvider());
            run.setBaseCurrency(last.getBaseCurrency());
            run.setCurrencies(last.getCurrencies());
        }
        return run;
    }

    public static DividendSyncDTO pendingDividendSync(final BatchExecutionDTO execution,
            final DividendSyncDTO last, final boolean force) {
        final DividendSyncDTO run = new DividendSyncDTO();
        run.setStatus(DividendSyncStatus.RUNNING);
        run.setTrigger(scheduled(execution)
                       ? DividendSyncTrigger.SCHEDULED
                       : DividendSyncTrigger.MANUAL);
        run.setStartedAt(startedAt(execution));
        run.setForce(force);
        if (last != null) {
            run.setProvider(last.getProvider());
            run.setLastSuccessAt(last.getLastSuccessAt());
        }
        return run;
    }

    public static EarningsSyncDTO pendingEarningsSync(final BatchExecutionDTO execution,
            final EarningsSyncDTO last, final boolean force) {
        final EarningsSyncDTO run = new EarningsSyncDTO();
        run.setStatus(EarningsSyncStatus.RUNNING);
        run.setTrigger(scheduled(execution)
                       ? EarningsSyncTrigger.SCHEDULED
                       : EarningsSyncTrigger.MANUAL);
        run.setStartedAt(startedAt(execution));
        run.setForce(force);
        if (last != null) {
            run.setProvider(last.getProvider());
            run.setLastSuccessAt(last.getLastSuccessAt());
        }
        return run;
    }

    /**
     * When the execution was requested, in the time zone of the runs of accounting.
     */
    static LocalDateTime startedAt(final BatchExecutionDTO execution) {
        return LocalDateTime.ofInstant(execution.getCreateTime(), ZoneId.systemDefault());
    }

    private static boolean scheduled(final BatchExecutionDTO execution) {
        return execution.getSource() == BatchExecutionSource.SCHEDULED;
    }

    private static StartBatchJobDTO request(final Map<String, Object> parameters) {
        final StartBatchJobDTO request = new StartBatchJobDTO();
        request.setParameters(new HashMap<>(parameters));
        return request;
    }

    @FunctionalInterface
    public interface Read<T> {
        T read() throws DataNotFoundException;
    }
}
