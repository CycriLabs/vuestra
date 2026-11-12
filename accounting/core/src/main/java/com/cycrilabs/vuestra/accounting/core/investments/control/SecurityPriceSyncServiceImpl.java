package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.core.investments.job.SecurityPriceSyncJob;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProviders;
import com.cycrilabs.vuestra.accounting.core.sync.control.SyncBatchJobs;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class SecurityPriceSyncServiceImpl implements SecurityPriceSyncService {
    private final SecurityPriceSynchronizer synchronizer;
    private final MarketDataProviders providers;
    private final RequestExecutionContext requestExecutionContext;
    private final SyncBatchJobs batchJobs;

    @Override
    public SecurityPriceSyncDTO synchronize(final SyncSecurityPricesDTO payload) {
        final Set<UUID> requested = payload == null ? null : payload.getSecurityIds();
        final Set<UUID> securityIds = requested == null || requested.isEmpty() ? null : requested;
        final Map<String, String> parameters = securityIds == null
                                               ? Map.of()
                                               : Map.of(SecurityPriceSyncJob.SECURITY_IDS,
                                                       securityIds.stream()
                                                               .map(UUID::toString)
                                                               .collect(Collectors.joining(",")));
        providers.require();
        if (requestExecutionContext.isValidateOnly()) {
            if (synchronizer.isRunning()) {
                throw new SecurityPriceSyncInProgressException();
            }
            batchJobs.validateStart(SecurityPriceSyncJob.JOB_NAME, parameters,
                    SecurityPriceSyncInProgressException::new);
            return null;
        }
        final SecurityPriceSyncDTO run = synchronizer.reserve(securityIds);
        batchJobs.start(SecurityPriceSyncJob.JOB_NAME, parameters, synchronizer::release,
                SecurityPriceSyncInProgressException::new);
        return run;
    }

    @Override
    public SecurityPriceSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No security-price synchronization was started yet"));
    }
}
