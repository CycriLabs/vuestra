package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.Optional;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncStatus;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.DividendSync;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.DividendsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DividendsQueryServiceImpl implements DividendsQueryService {
    private final DividendSyncService syncService;
    private final AccountingSyncJobs syncJobs;

    /**
     * The run of accounting, or a run reported as running while its batch job is starting.
     */
    @Override
    public DividendSyncDTO readSync() throws DataNotFoundException {
        final DividendSyncDTO last = AccountingSyncJobs.last(syncService::read);
        return syncJobs.pending(DividendSync.JOB_NAME, last == null ? null : last.getStartedAt(),
                        last != null && last.getStatus() == DividendSyncStatus.RUNNING)
                .map(execution -> AccountingSyncJobs.pendingDividendSync(execution, last, false))
                .or(() -> Optional.ofNullable(last))
                .orElseThrow(() -> new DataNotFoundException(
                        "No dividend synchronization was started yet"));
    }
}
