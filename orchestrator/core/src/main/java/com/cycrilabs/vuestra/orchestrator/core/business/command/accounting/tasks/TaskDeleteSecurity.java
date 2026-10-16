package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteSecurity extends ServiceTask {
    private final SecuritiesService securitiesService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        // the process reports only errors of the validating task to the caller, so the security
        // is checked for trades there and only deleted afterward
        requestExecutionContext.setValidateOnly(generalVariableAccessor.isValidateOnly());
        try {
            securitiesService.delete(id);
        } catch (final DataNotFoundException | InvalidInvestmentException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
