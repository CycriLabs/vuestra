package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface AccountTradesCommandService {
    ProcessResponseDTO<TradeDTO> create(final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<CreateTradeDTO> payload);

    ProcessResponseDTO<Void> delete(final UUID accountId, final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
