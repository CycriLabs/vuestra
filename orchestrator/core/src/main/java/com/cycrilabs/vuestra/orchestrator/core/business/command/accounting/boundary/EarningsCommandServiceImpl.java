package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.EarningsSync;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.EarningsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;

/**
 * Starts the batch job that synchronizes the earnings, without a process; accounting validates
 * the request first.
 */
@RequiredArgsConstructor
@RequestScoped
public class EarningsCommandServiceImpl implements EarningsCommandService {
    private final EarningsSyncService earningsSyncService;
    private final AccountingSyncJobs syncJobs;

    @Override
    public EarningsSyncDTO synchronize(final SyncEarningsDTO payload) {
        syncJobs.validate(() -> earningsSyncService.synchronize(payload));
        final boolean force = payload != null && payload.isForce();
        final BatchExecutionDTO execution = syncJobs.start(EarningsSync.JOB_NAME,
                Map.of(EarningsSync.FORCE, Boolean.valueOf(force)), EarningsSyncInProgressException::new);
        return AccountingSyncJobs.pendingEarningsSync(execution,
                AccountingSyncJobs.last(earningsSyncService::read), force);
    }
}
