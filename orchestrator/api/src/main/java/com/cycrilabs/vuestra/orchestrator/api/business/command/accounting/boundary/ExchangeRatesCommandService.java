package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface ExchangeRatesCommandService {
    ProcessResponseDTO<ExchangeRateDTO> set(
            @NotNull @Valid final ProcessRequestDTO<SetExchangeRateDTO> payload);

    ProcessResponseDTO<Void> delete(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    ProcessResponseDTO<ExchangeRateSyncDTO> synchronize(
            @NotNull @Valid final ProcessRequestDTO<SyncExchangeRatesDTO> payload);
}
