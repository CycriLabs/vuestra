package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.ExchangeRateSync;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.ExchangeRatesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteExchangeRateProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.SetExchangeRateProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesCommandServiceImpl implements ExchangeRatesCommandService {
    private final ProcessStarter processStarter;
    private final ExchangeRateSyncService exchangeRateSyncService;
    private final AccountingSyncJobs syncJobs;

    @Override
    public ProcessResponseDTO<ExchangeRateDTO> set(
            final ProcessRequestDTO<SetExchangeRateDTO> request) {
        return processStarter.startProcess(SetExchangeRateProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(DeleteExchangeRateProcess.class, request, variables);
    }

    @Override
    public ExchangeRateSyncDTO synchronize(final SyncExchangeRatesDTO request) {
        // the synchronization runs as a batch job, without a process; accounting validates the
        // request first
        syncJobs.validate(() -> exchangeRateSyncService.synchronize(request));
        final Map<String, Object> parameters = new HashMap<>();
        if (request != null && request.getStartDate() != null) {
            parameters.put(ExchangeRateSync.START_DATE, request.getStartDate().toString());
        }
        if (request != null && request.getEndDate() != null) {
            parameters.put(ExchangeRateSync.END_DATE, request.getEndDate().toString());
        }
        final BatchExecutionDTO execution = syncJobs.start(ExchangeRateSync.JOB_NAME, parameters,
                ExchangeRateSyncInProgressException::new);
        return AccountingSyncJobs.pendingExchangeRateSync(execution,
                AccountingSyncJobs.last(exchangeRateSyncService::read), request);
    }
}
