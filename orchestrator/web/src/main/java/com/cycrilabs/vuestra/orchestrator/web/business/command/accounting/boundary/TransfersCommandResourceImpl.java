package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.TransfersCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.TransfersCommandResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class TransfersCommandResourceImpl implements TransfersCommandResource {
    private final TransfersCommandService service;

    @Override
    public ProcessResponseDTO<TransferDTO> create(
            final ProcessRequestDTO<TransferTransactionDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<TransferDTO> link(final ProcessRequestDTO<LinkTransferDTO> request) {
        return service.link(request);
    }

    @Override
    public ProcessResponseDTO<ListDTO<TransferDTO>> match(
            final ProcessRequestDTO<MatchTransfersDTO> request) {
        return service.match(request);
    }

    @Override
    public ProcessResponseDTO<Void> confirm(final UUID id,
            final ProcessRequestDTO<ConfirmTransferDTO> request) {
        return service.confirm(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> reject(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.reject(id, request);
    }
}
