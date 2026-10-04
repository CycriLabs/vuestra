package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface TransfersCommandService {
    ProcessResponseDTO<TransferDTO> create(
            @NotNull @Valid final ProcessRequestDTO<TransferTransactionDTO> payload);

    ProcessResponseDTO<TransferDTO> link(
            @NotNull @Valid final ProcessRequestDTO<LinkTransferDTO> payload);

    ProcessResponseDTO<ListDTO<TransferDTO>> match(
            @NotNull @Valid final ProcessRequestDTO<MatchTransfersDTO> payload);

    ProcessResponseDTO<Void> confirm(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<ConfirmTransferDTO> payload);

    ProcessResponseDTO<Void> reject(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
