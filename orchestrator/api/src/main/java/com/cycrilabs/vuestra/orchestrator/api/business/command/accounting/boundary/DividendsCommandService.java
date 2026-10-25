package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface DividendsCommandService {
    ProcessResponseDTO<DividendSyncDTO> synchronize(
            @NotNull @Valid final ProcessRequestDTO<SyncDividendsDTO> payload);
}
