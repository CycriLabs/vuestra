package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.accounting.core.dividends.job.DividendSyncJob;
import com.cycrilabs.vuestra.accounting.core.sync.control.SyncBatchJobs;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class DividendSyncServiceImpl implements DividendSyncService {
    private final DividendSynchronizer synchronizer;
    private final DividendProviders providers;
    private final RequestExecutionContext requestExecutionContext;
    private final SyncBatchJobs batchJobs;

    @Override
    public DividendSyncDTO synchronize(final SyncDividendsDTO payload) {
        final boolean force = payload != null && payload.isForce();
        final Map<String, String> parameters = Map.of(DividendSyncJob.FORCE, String.valueOf(force));
        providers.require();
        if (requestExecutionContext.isValidateOnly()) {
            if (synchronizer.isRunning()) {
                throw new DividendSyncInProgressException();
            }
            batchJobs.validateStart(DividendSyncJob.JOB_NAME, parameters,
                    DividendSyncInProgressException::new);
            return null;
        }
        final DividendSyncDTO run = synchronizer.reserve(force);
        batchJobs.start(DividendSyncJob.JOB_NAME, parameters, synchronizer::release,
                DividendSyncInProgressException::new);
        return run;
    }

    @Override
    public DividendSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No dividend synchronization was started yet"));
    }
}
