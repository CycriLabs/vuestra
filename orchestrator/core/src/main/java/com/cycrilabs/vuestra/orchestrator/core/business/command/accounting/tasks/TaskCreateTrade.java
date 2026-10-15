package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.TradesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateTrade extends ServiceTask {
    private final TradesService tradesService;

    @Override
    protected void execute() {
        final UUID accountId = getVariable(AccountingProcessConstants.ACCOUNT_ID, UUID.class);
        final CreateTradeDTO payload = generalVariableAccessor.getPayload(CreateTradeDTO.class);

        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            // the process reports only errors of this task to the caller, so the trade is
            // validated here and not only when it is created
            try {
                tradesService.validate(accountId, payload);
            } catch (final DataNotFoundException | InvalidInvestmentException
                           | MissingExchangeRateException e) {
                throw new ProcessValidationError(e.getMessage());
            }
            return;
        }

        try {
            final TradeDTO trade = tradesService.create(accountId, payload);
            generalVariableAccessor.setProcessResult(trade);
        } catch (final DataNotFoundException | InvalidInvestmentException
                       | MissingExchangeRateException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
