package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeDividends extends ServiceTask {
    private final DividendSyncService dividendSyncService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncDividendsDTO payload = generalVariableAccessor.getPayload(SyncDividendsDTO.class);

        requestExecutionContext.setValidateOnly(validateOnly);

        // a run in progress and a missing provider are not validation errors: they leave the
        // process and are answered with 409 and 503 by the resource
        final DividendSyncDTO result = dividendSyncService.synchronize(payload);
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(result);
        }
    }
}
