package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSetSecurityPrice extends ServiceTask {
    private final SecuritiesService securitiesService;

    @Override
    protected void execute() {
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final SetSecurityPriceDTO payload =
                generalVariableAccessor.getPayload(SetSecurityPriceDTO.class);

        try {
            if (generalVariableAccessor.isValidateOnly()) {
                final List<APIErrorDetailDTO> validationResult =
                        beanValidationService.validate(payload);
                if (!validationResult.isEmpty()) {
                    throw new ProcessValidationError(validationResult);
                }
                securitiesService.read(id);
            } else {
                final SecurityPriceDTO price = securitiesService.setPrice(id, payload);
                generalVariableAccessor.setProcessResult(price);
            }
        } catch (final DataNotFoundException | MissingExchangeRateException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
