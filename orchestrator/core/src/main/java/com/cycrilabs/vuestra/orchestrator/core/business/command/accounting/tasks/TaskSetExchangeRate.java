package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSetExchangeRate extends ServiceTask {
    private final ExchangeRatesService exchangeRatesService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SetExchangeRateDTO payload =
                generalVariableAccessor.getPayload(SetExchangeRateDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        try {
            final ExchangeRateDTO rate = exchangeRatesService.set(payload);
            generalVariableAccessor.setProcessResult(rate);
        } catch (final InvalidExchangeRateException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
