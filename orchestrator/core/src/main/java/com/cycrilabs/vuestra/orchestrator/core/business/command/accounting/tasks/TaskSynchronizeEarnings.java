package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeEarnings extends ServiceTask {
    private final EarningsSyncService earningsSyncService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncEarningsDTO payload = generalVariableAccessor.getPayload(SyncEarningsDTO.class);

        requestExecutionContext.setValidateOnly(validateOnly);

        // a run in progress and a missing provider are not validation errors: they leave the
        // process and are answered with 409 and 503 by the resource
        final EarningsSyncDTO result = earningsSyncService.synchronize(payload);
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(result);
        }
    }
}
