package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.SecurityPriceSync;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Starts the batch job that synchronizes the prices; accounting validates the request first.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskSynchronizeSecurityPrices extends ServiceTask {
    private final SecurityPriceSyncService securityPriceSyncService;
    private final AccountingSyncJobs syncJobs;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final SyncSecurityPricesDTO payload =
                generalVariableAccessor.getPayload(SyncSecurityPricesDTO.class);

        // a run in progress and disabled market data are not validation errors: they leave the
        // process and are answered with 409 and 503 by the resource
        requestExecutionContext.setValidateOnly(true);
        securityPriceSyncService.synchronize(payload);
        requestExecutionContext.setValidateOnly(validateOnly);

        final Set<UUID> securityIds = payload == null ? null : payload.getSecurityIds();
        final Map<String, String> parameters = securityIds == null || securityIds.isEmpty()
                                               ? Map.of()
                                               : Map.of(SecurityPriceSync.SECURITY_IDS,
                                                       securityIds.stream()
                                                               .map(UUID::toString)
                                                               .collect(Collectors.joining(",")));
        if (validateOnly) {
            syncJobs.validateStart(SecurityPriceSync.JOB_NAME, parameters,
                    SecurityPriceSyncInProgressException::new);
            return;
        }
        final BatchExecutionDTO execution = syncJobs.start(SecurityPriceSync.JOB_NAME, parameters,
                SecurityPriceSyncInProgressException::new);
        generalVariableAccessor.setProcessResult(AccountingSyncJobs.pendingPriceSync(execution,
                AccountingSyncJobs.last(securityPriceSyncService::read)));
    }
}
