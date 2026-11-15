package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.DividendSync;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.DividendsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;

/**
 * Starts the batch job that synchronizes the dividends, without a process; accounting validates
 * the request first.
 */
@RequiredArgsConstructor
@RequestScoped
public class DividendsCommandServiceImpl implements DividendsCommandService {
    private final DividendSyncService dividendsSyncService;
    private final AccountingSyncJobs syncJobs;

    @Override
    public DividendSyncDTO synchronize(final SyncDividendsDTO payload) {
        syncJobs.validate(() -> dividendsSyncService.synchronize(payload));
        final boolean force = payload != null && payload.isForce();
        final BatchExecutionDTO execution = syncJobs.start(DividendSync.JOB_NAME,
                Map.of(DividendSync.FORCE, Boolean.valueOf(force)), DividendSyncInProgressException::new);
        return AccountingSyncJobs.pendingDividendSync(execution,
                AccountingSyncJobs.last(dividendsSyncService::read), force);
    }
}
