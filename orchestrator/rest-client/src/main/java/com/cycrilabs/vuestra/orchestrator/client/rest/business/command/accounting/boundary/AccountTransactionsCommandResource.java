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

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.UpdateTransactionAttributesDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.entity.AttachReceiptProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.entity.CreateReceiptTransactionProcessRequestDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountTransactionsCommandResource {
    @POST
    ProcessResponseDTO<TransactionDTO> create(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<CreateTransactionDTO> payload);

    @POST
    @Path("{id}")
    ProcessResponseDTO<TransactionDTO> update(@PathParam("accountId") final UUID accountId,
            @PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateTransactionAttributesDTO> payload);

    @POST
    @Path("discard-draft-transaction")
    ProcessResponseDTO<TransactionDTO> discardDraftTransaction(
            @PathParam("accountId") final UUID accountId,
            @NotNull final ProcessRequestDTO<DiscardDraftTransactionDTO> payload);

    @POST
    @Path("apply-draft-transaction")
    ProcessResponseDTO<TransactionDTO> applyDraftTransaction(
            @PathParam("accountId") final UUID accountId,
            @NotNull final ProcessRequestDTO<ApplyDraftTransactionDTO> payload);

    /**
     * Correct the date, the amount and the description of a draft transaction, and the amounts of
     * its items. Missing fields and items stay unchanged.
     */
    @POST
    @Path("update-draft-transaction")
    ProcessResponseDTO<TransactionDTO> updateDraftTransaction(
            @PathParam("accountId") final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<UpdateDraftTransactionDTO> payload);

    /**
     * Create a draft transaction from the image of a receipt and attach the receipt to it.
     */
    @POST
    @Path("receipt-transaction")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<TransactionDTO> createReceiptTransaction(
            @PathParam("accountId") final UUID accountId,
            @NotNull final CreateReceiptTransactionProcessRequestDTO payload);

    /**
     * Attach the image of a receipt to a transaction without one. The items of the transaction are
     * replaced with those of the receipt.
     */
    @POST
    @Path("attach-receipt")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<TransactionDTO> attachReceipt(@PathParam("accountId") final UUID accountId,
            @NotNull final AttachReceiptProcessRequestDTO payload);
}
