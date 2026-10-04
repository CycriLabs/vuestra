package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountValuationsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountValuationsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountValuationsCommandResourceImpl implements AccountValuationsCommandResource {
    private final AccountValuationsCommandService service;

    @Override
    public ProcessResponseDTO<ValuationDTO> create(final UUID accountId,
            final ProcessRequestDTO<CreateValuationDTO> request) {
        return service.create(accountId, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID accountId, final UUID id,
            final ProcessRequestDTO<UpdateValuationDTO> request) {
        return service.update(accountId, id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID accountId, final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(accountId, id, request);
    }

    @Override
    public ProcessResponseDTO<ReconciliationDTO> reconcile(final UUID accountId,
            final ProcessRequestDTO<ReconcileAccountDTO> request) {
        return service.reconcile(accountId, request);
    }
}
