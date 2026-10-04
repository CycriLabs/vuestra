package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.boundary.ValuationsService;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskReconcileAccount extends ServiceTask {
    private final ValuationsService valuationsService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID accountId = getVariable(AccountingProcessConstants.ACCOUNT_ID, UUID.class);
        final ReconcileAccountDTO payload =
                generalVariableAccessor.getPayload(ReconcileAccountDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        try {
            final ReconciliationDTO result = valuationsService.reconcile(accountId, payload);
            generalVariableAccessor.setProcessResult(result);
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
