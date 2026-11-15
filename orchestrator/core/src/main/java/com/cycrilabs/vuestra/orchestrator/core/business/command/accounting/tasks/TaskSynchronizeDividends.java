package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.Map;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.DividendSync;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Starts the batch job that synchronizes the dividends; accounting validates the request first.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeDividends extends ServiceTask {
    private final DividendSyncService dividendSyncService;
    private final AccountingSyncJobs syncJobs;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncDividendsDTO payload = generalVariableAccessor.getPayload(SyncDividendsDTO.class);

        // a run in progress and a missing provider are not validation errors: they leave the
        // process and are answered with 409 and 503 by the resource
        requestExecutionContext.setValidateOnly(true);
        dividendSyncService.synchronize(payload);
        requestExecutionContext.setValidateOnly(validateOnly);

        final boolean force = payload != null && payload.isForce();
        final Map<String, Object> parameters = Map.of(DividendSync.FORCE, Boolean.valueOf(force));
        if (validateOnly) {
            syncJobs.validateStart(DividendSync.JOB_NAME, parameters,
                    DividendSyncInProgressException::new);
            return;
        }
        final BatchExecutionDTO execution = syncJobs.start(DividendSync.JOB_NAME, parameters,
                DividendSyncInProgressException::new);
        generalVariableAccessor.setProcessResult(AccountingSyncJobs.pendingDividendSync(execution,
                AccountingSyncJobs.last(dividendSyncService::read), force));
    }
}
