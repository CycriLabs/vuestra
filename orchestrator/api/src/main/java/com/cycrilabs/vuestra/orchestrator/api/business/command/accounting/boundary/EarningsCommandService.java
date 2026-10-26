package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface EarningsCommandService {
    ProcessResponseDTO<EarningsSyncDTO> synchronize(
            @NotNull @Valid final ProcessRequestDTO<SyncEarningsDTO> payload);
}
