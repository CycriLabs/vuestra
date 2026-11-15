package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.SecurityPriceSync;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.SecuritiesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateSecurityProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteSecurityProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.SetSecurityPriceProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateSecurityProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesCommandServiceImpl implements SecuritiesCommandService {
    private final ProcessStarter processStarter;
    private final SecurityPriceSyncService securityPriceSyncService;
    private final AccountingSyncJobs syncJobs;

    @Override
    public ProcessResponseDTO<SecurityDTO> create(
            final ProcessRequestDTO<CreateSecurityDTO> request) {
        return processStarter.startProcess(CreateSecurityProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateSecurityDTO> request) {
        return processStarter.startProcess(UpdateSecurityProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return processStarter.startProcess(DeleteSecurityProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<SecurityPriceDTO> setPrice(final UUID id,
            final ProcessRequestDTO<SetSecurityPriceDTO> request) {
        return processStarter.startProcess(SetSecurityPriceProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public SecurityPriceSyncDTO synchronizePrices(final SyncSecurityPricesDTO request) {
        // the synchronization runs as a batch job, without a process; accounting validates the
        // request first
        syncJobs.validate(() -> securityPriceSyncService.synchronize(request));
        final Set<UUID> securityIds = request == null ? null : request.getSecurityIds();
        final Map<String, Object> parameters = securityIds == null || securityIds.isEmpty()
                                               ? Map.of()
                                               : Map.of(SecurityPriceSync.SECURITY_IDS,
                                                       securityIds.stream()
                                                               .map(UUID::toString)
                                                               .collect(Collectors.joining(",")));
        final BatchExecutionDTO execution = syncJobs.start(SecurityPriceSync.JOB_NAME, parameters,
                SecurityPriceSyncInProgressException::new);
        return AccountingSyncJobs.pendingPriceSync(execution,
                AccountingSyncJobs.last(securityPriceSyncService::read));
    }
}
