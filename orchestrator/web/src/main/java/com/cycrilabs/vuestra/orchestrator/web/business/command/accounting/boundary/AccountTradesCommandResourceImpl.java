package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountTradesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountTradesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountTradesCommandResourceImpl implements AccountTradesCommandResource {
    private final AccountTradesCommandService service;

    @Override
    public ProcessResponseDTO<TradeDTO> create(final UUID accountId,
            final ProcessRequestDTO<CreateTradeDTO> request) {
        return service.create(accountId, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID accountId, final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(accountId, id, request);
    }
}
