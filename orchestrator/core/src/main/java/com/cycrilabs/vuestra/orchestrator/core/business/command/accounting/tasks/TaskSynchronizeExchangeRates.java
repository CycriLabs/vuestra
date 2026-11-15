package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.HashMap;
import java.util.Map;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.ExchangeRateSync;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Starts the batch job that synchronizes the exchange rates; accounting validates the request
 * first.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeExchangeRates extends ServiceTask {
    private final ExchangeRateSyncService exchangeRateSyncService;
    private final AccountingSyncJobs syncJobs;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncExchangeRatesDTO payload =
                generalVariableAccessor.getPayload(SyncExchangeRatesDTO.class);

        final Map<String, Object> parameters = new HashMap<>();
        if (payload != null && payload.getStartDate() != null) {
            parameters.put(ExchangeRateSync.START_DATE, payload.getStartDate().toString());
        }
        if (payload != null && payload.getEndDate() != null) {
            parameters.put(ExchangeRateSync.END_DATE, payload.getEndDate().toString());
        }
        try {
            requestExecutionContext.setValidateOnly(true);
            exchangeRateSyncService.synchronize(payload);
            requestExecutionContext.setValidateOnly(validateOnly);
            if (validateOnly) {
                syncJobs.validateStart(ExchangeRateSync.JOB_NAME, parameters,
                        ExchangeRateSyncInProgressException::new);
                return;
            }
            final BatchExecutionDTO execution = syncJobs.start(ExchangeRateSync.JOB_NAME,
                    parameters, ExchangeRateSyncInProgressException::new);
            generalVariableAccessor.setProcessResult(AccountingSyncJobs.pendingExchangeRateSync(
                    execution, AccountingSyncJobs.last(exchangeRateSyncService::read), payload));
        } catch (final InvalidExchangeRateException | ExchangeRateSyncUnavailableException
                       | ExchangeRateSyncInProgressException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
