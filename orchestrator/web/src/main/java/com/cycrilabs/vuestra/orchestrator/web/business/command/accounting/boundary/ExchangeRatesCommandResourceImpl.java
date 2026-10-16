package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.ExchangeRatesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.ExchangeRatesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesCommandResourceImpl implements ExchangeRatesCommandResource {
    private final ExchangeRatesCommandService service;

    @Override
    public ProcessResponseDTO<ExchangeRateDTO> set(
            final ProcessRequestDTO<SetExchangeRateDTO> request) {
        return service.set(request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(id, request);
    }

    @Override
    public ProcessResponseDTO<ExchangeRateSyncDTO> synchronize(
            final ProcessRequestDTO<SyncExchangeRatesDTO> request) {
        return service.synchronize(request);
    }
}
