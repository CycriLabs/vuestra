package com.cycrilabs.vuestra.accounting.core.earnings.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class EarningsSyncServiceImpl implements EarningsSyncService {
    private final EarningsSynchronizer synchronizer;
    private final EarningsProviders providers;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public EarningsSyncDTO synchronize(final SyncEarningsDTO payload) {
        if (requestExecutionContext.isValidateOnly()) {
            providers.require();
            if (synchronizer.isRunning()) {
                throw new EarningsSyncInProgressException();
            }
            return null;
        }
        return synchronizer.run(trigger(payload),
                payload != null && payload.isForce());
    }

    @Override
    public EarningsSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No earnings synchronization was started yet"));
    }

    private static EarningsSyncTrigger trigger(final SyncEarningsDTO payload) {
        return payload == null || payload.getTrigger() == null
               ? EarningsSyncTrigger.MANUAL
               : payload.getTrigger();
    }
}
