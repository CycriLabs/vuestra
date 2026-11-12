package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.LocalDate;
import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.job.ExchangeRateSyncJob;
import com.cycrilabs.vuestra.accounting.core.sync.control.SyncBatchJobs;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRateSyncServiceImpl implements ExchangeRateSyncService {
    private final ExchangeRateSynchronizer synchronizer;
    private final ExchangeRateProviders providers;
    private final RequestExecutionContext requestExecutionContext;
    private final SyncBatchJobs batchJobs;

    @Override
    public ExchangeRateSyncDTO synchronize(final SyncExchangeRatesDTO payload) {
        final LocalDate today = LocalDate.now();
        final LocalDate endDate = payload == null || payload.getEndDate() == null
                                  ? today
                                  : payload.getEndDate();
        final LocalDate startDate = payload == null || payload.getStartDate() == null
                                    ? synchronizer.defaultStartDate(endDate)
                                    : payload.getStartDate();
        ExchangeRateValidator.validateSyncRange(startDate, endDate, today);
        providers.require();
        final Map<String, String> parameters = Map.of(
                ExchangeRateSyncJob.START_DATE, startDate.toString(),
                ExchangeRateSyncJob.END_DATE, endDate.toString());
        if (requestExecutionContext.isValidateOnly()) {
            if (synchronizer.isRunning()) {
                throw new ExchangeRateSyncInProgressException();
            }
            batchJobs.validateStart(ExchangeRateSyncJob.JOB_NAME, parameters,
                    ExchangeRateSyncInProgressException::new);
            return null;
        }
        final ExchangeRateSyncDTO run = synchronizer.reserve(startDate, endDate);
        batchJobs.start(ExchangeRateSyncJob.JOB_NAME, parameters, synchronizer::release,
                ExchangeRateSyncInProgressException::new);
        return run;
    }

    @Override
    public ExchangeRateSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No exchange-rate synchronization was started yet"));
    }
}
