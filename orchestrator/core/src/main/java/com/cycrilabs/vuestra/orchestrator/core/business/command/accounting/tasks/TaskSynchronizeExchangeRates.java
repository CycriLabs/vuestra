package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeExchangeRates extends ServiceTask {
    private final ExchangeRateSyncService exchangeRateSyncService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncExchangeRatesDTO payload =
                generalVariableAccessor.getPayload(SyncExchangeRatesDTO.class);

        requestExecutionContext.setValidateOnly(validateOnly);

        try {
            final ExchangeRateSyncDTO result = exchangeRateSyncService.synchronize(payload);
            if (!validateOnly) {
                generalVariableAccessor.setProcessResult(result);
            }
        } catch (final InvalidExchangeRateException | ExchangeRateSyncUnavailableException
                       | ExchangeRateSyncInProgressException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
