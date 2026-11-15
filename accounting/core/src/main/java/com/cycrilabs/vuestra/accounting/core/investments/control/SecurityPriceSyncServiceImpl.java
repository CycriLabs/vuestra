package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProviders;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class SecurityPriceSyncServiceImpl implements SecurityPriceSyncService {
    private final SecurityPriceSynchronizer synchronizer;
    private final MarketDataProviders providers;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public SecurityPriceSyncDTO synchronize(final SyncSecurityPricesDTO payload) {
        final Set<UUID> securityIds = payload == null ? null : payload.getSecurityIds();
        if (requestExecutionContext.isValidateOnly()) {
            providers.require();
            if (synchronizer.isRunning()) {
                throw new SecurityPriceSyncInProgressException();
            }
            return null;
        }
        return synchronizer.run(trigger(payload),
                securityIds == null || securityIds.isEmpty() ? null : securityIds);
    }

    @Override
    public SecurityPriceSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No security-price synchronization was started yet"));
    }

    private static SecurityPriceSyncTrigger trigger(final SyncSecurityPricesDTO payload) {
        return payload == null || payload.getTrigger() == null
               ? SecurityPriceSyncTrigger.MANUAL
               : payload.getTrigger();
    }
}
