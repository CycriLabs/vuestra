package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.accounting.core.earnings.job.EarningsSyncJob;
import com.cycrilabs.vuestra.accounting.core.sync.control.SyncBatchJobs;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class EarningsSyncServiceImpl implements EarningsSyncService {
    private final EarningsSynchronizer synchronizer;
    private final EarningsProviders providers;
    private final RequestExecutionContext requestExecutionContext;
    private final SyncBatchJobs batchJobs;

    @Override
    public EarningsSyncDTO synchronize(final SyncEarningsDTO payload) {
        final boolean force = payload != null && payload.isForce();
        final Map<String, String> parameters = Map.of(EarningsSyncJob.FORCE, String.valueOf(force));
        providers.require();
        if (requestExecutionContext.isValidateOnly()) {
            if (synchronizer.isRunning()) {
                throw new EarningsSyncInProgressException();
            }
            batchJobs.validateStart(EarningsSyncJob.JOB_NAME, parameters,
                    EarningsSyncInProgressException::new);
            return null;
        }
        final EarningsSyncDTO run = synchronizer.reserve(force);
        batchJobs.start(EarningsSyncJob.JOB_NAME, parameters, synchronizer::release,
                EarningsSyncInProgressException::new);
        return run;
    }

    @Override
    public EarningsSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No earnings synchronization was started yet"));
    }
}
