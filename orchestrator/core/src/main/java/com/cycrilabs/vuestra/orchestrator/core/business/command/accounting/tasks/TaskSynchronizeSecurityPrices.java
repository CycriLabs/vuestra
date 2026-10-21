package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeSecurityPrices extends ServiceTask {
    private final SecurityPriceSyncService securityPriceSyncService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncSecurityPricesDTO payload =
                generalVariableAccessor.getPayload(SyncSecurityPricesDTO.class);

        requestExecutionContext.setValidateOnly(validateOnly);

        // a run in progress and disabled market data are not validation errors: they leave the
        // process and are answered with 409 and 503 by the resource
        final SecurityPriceSyncDTO result = securityPriceSyncService.synchronize(payload);
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(result);
        }
    }
}
