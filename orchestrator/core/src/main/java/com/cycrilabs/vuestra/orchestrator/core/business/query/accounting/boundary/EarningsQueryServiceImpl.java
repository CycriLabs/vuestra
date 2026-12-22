package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.Optional;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsService;
import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncStatus;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.EarningsSync;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.EarningsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class EarningsQueryServiceImpl implements EarningsQueryService {
    private final AccountAccess accountAccess;
    private final EarningsService service;
    private final EarningsSyncService syncService;
    private final AccountingSyncJobs syncJobs;

    @Override
    public EarningsCalendarDTO calendar(final EarningsCalendarFilterDTO filter) {
        return service.calendar(filter, accountAccess.context());
    }

    /**
     * The run of accounting, or a run reported as running while its batch job is starting.
     */
    @Override
    public EarningsSyncDTO readSync() throws DataNotFoundException {
        final EarningsSyncDTO last = AccountingSyncJobs.last(syncService::read);
        return syncJobs.pending(EarningsSync.JOB_NAME, last == null ? null : last.getStartedAt(),
                        last != null && last.getStatus() == EarningsSyncStatus.RUNNING)
                .map(execution -> AccountingSyncJobs.pendingEarningsSync(execution, last, false))
                .or(() -> Optional.ofNullable(last))
                .orElseThrow(() -> new DataNotFoundException(
                        "No earnings synchronization was started yet"));
    }
}
