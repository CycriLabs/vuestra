package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.UpdateTransactionAttributesDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

public interface AccountTransactionsCommandService {
    ProcessResponseDTO<TransactionDTO> create(final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<CreateTransactionDTO> payload);

    /**
     * Updates the attributes of a transaction that do not affect balances, e.g. its category.
     */
    ProcessResponseDTO<TransactionDTO> update(final UUID accountId, final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateTransactionAttributesDTO> payload);

    ProcessResponseDTO<TransactionDTO> discardDraftTransaction(
            final UUID accountId,
            @NotNull final ProcessRequestDTO<DiscardDraftTransactionDTO> payload);

    ProcessResponseDTO<TransactionDTO> applyDraftTransaction(
            final UUID accountId,
            @NotNull final ProcessRequestDTO<ApplyDraftTransactionDTO> payload);

    /**
     * Corrects the date, the amount and the description of a draft, and the amounts of its items.
     */
    ProcessResponseDTO<TransactionDTO> updateDraftTransaction(
            final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<UpdateDraftTransactionDTO> payload);

    /**
     * Creates a draft transaction with the data read from the receipt and attaches the receipt.
     */
    ProcessResponseDTO<TransactionDTO> createReceiptTransaction(
            final UUID accountId,
            @NotNull final UploadedFile receipt);

    /**
     * Attaches the receipt to a transaction without one and replaces the items of the transaction
     * with those read from the receipt.
     */
    ProcessResponseDTO<TransactionDTO> attachReceipt(final UUID accountId,
            @NotNull final AttachReceiptProcessRequestDTO payload);
}
