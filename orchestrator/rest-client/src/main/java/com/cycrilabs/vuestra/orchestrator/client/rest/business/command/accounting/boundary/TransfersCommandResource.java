package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransfersCommandResource {
    /**
     * Moves money between two accounts; creates both transactions and a confirmed transfer.
     */
    @POST
    ProcessResponseDTO<TransferDTO> create(
            @NotNull @Valid final ProcessRequestDTO<TransferTransactionDTO> payload);

    /**
     * Links two existing transactions as a confirmed transfer.
     */
    @POST
    @Path("link")
    ProcessResponseDTO<TransferDTO> link(
            @NotNull @Valid final ProcessRequestDTO<LinkTransferDTO> payload);

    /**
     * Suggests pending transfers for unlinked transactions that look like a transfer.
     */
    @POST
    @Path("match")
    ProcessResponseDTO<ListDTO<TransferDTO>> match(
            @NotNull @Valid final ProcessRequestDTO<MatchTransfersDTO> payload);

    @POST
    @Path("{id}/confirm")
    ProcessResponseDTO<Void> confirm(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<ConfirmTransferDTO> payload);

    /**
     * Unlinks the transactions of a transfer and prevents them from being suggested again.
     */
    @POST
    @Path("{id}/reject")
    ProcessResponseDTO<Void> reject(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
