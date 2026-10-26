package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.EarningsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.SynchronizeEarningsProcess;

@RequiredArgsConstructor
@RequestScoped
public class EarningsCommandServiceImpl implements EarningsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<EarningsSyncDTO> synchronize(
            final ProcessRequestDTO<SyncEarningsDTO> request) {
        return processStarter.startProcess(SynchronizeEarningsProcess.class, request);
    }
}
