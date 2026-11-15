package com.cycrilabs.vuestra.accounting.core.dividends.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class DividendSyncServiceImpl implements DividendSyncService {
    private final DividendSynchronizer synchronizer;
    private final DividendProviders providers;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public DividendSyncDTO synchronize(final SyncDividendsDTO payload) {
        if (requestExecutionContext.isValidateOnly()) {
            providers.require();
            if (synchronizer.isRunning()) {
                throw new DividendSyncInProgressException();
            }
            return null;
        }
        return synchronizer.run(trigger(payload),
                payload != null && payload.isForce());
    }

    @Override
    public DividendSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No dividend synchronization was started yet"));
    }

    private static DividendSyncTrigger trigger(final SyncDividendsDTO payload) {
        return payload == null || payload.getTrigger() == null
               ? DividendSyncTrigger.MANUAL
               : payload.getTrigger();
    }
}
