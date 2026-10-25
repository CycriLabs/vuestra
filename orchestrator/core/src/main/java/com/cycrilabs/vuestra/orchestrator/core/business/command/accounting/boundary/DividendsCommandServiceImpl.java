package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.DividendsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.SynchronizeDividendsProcess;

@RequiredArgsConstructor
@RequestScoped
public class DividendsCommandServiceImpl implements DividendsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<DividendSyncDTO> synchronize(
            final ProcessRequestDTO<SyncDividendsDTO> request) {
        return processStarter.startProcess(SynchronizeDividendsProcess.class, request);
    }
}
