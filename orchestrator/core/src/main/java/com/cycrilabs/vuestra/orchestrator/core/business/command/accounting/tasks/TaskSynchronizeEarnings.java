package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.Map;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.EarningsSync;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Starts the batch job that synchronizes the earnings; accounting validates the request first.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeEarnings extends ServiceTask {
    private final EarningsSyncService earningsSyncService;
    private final AccountingSyncJobs syncJobs;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncEarningsDTO payload = generalVariableAccessor.getPayload(SyncEarningsDTO.class);

        // a run in progress and a missing provider are not validation errors: they leave the
        // process and are answered with 409 and 503 by the resource
        requestExecutionContext.setValidateOnly(true);
        earningsSyncService.synchronize(payload);
        requestExecutionContext.setValidateOnly(validateOnly);

        final boolean force = payload != null && payload.isForce();
        final Map<String, Object> parameters = Map.of(EarningsSync.FORCE, Boolean.valueOf(force));
        if (validateOnly) {
            syncJobs.validateStart(EarningsSync.JOB_NAME, parameters,
                    EarningsSyncInProgressException::new);
            return;
        }
        final BatchExecutionDTO execution = syncJobs.start(EarningsSync.JOB_NAME, parameters,
                EarningsSyncInProgressException::new);
        generalVariableAccessor.setProcessResult(AccountingSyncJobs.pendingEarningsSync(execution,
                AccountingSyncJobs.last(earningsSyncService::read), force));
    }
}
