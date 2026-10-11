package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountTransactionsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.CreateReceiptTransactionProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.UpdateTransactionAttributesDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.AccountTransactionsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsCommandResourceImpl implements AccountTransactionsCommandResource {
    private final AccountTransactionsCommandService service;

    @Override
    public ProcessResponseDTO<TransactionDTO> create(final UUID accountId,
            final ProcessRequestDTO<CreateTransactionDTO> request) {
        return service.create(accountId, request);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> update(final UUID accountId, final UUID id,
            final ProcessRequestDTO<UpdateTransactionAttributesDTO> request) {
        return service.update(accountId, id, request);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> discardDraftTransaction(final UUID accountId,
            final ProcessRequestDTO<DiscardDraftTransactionDTO> request) {
        return service.discardDraftTransaction(accountId, request);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> applyDraftTransaction(final UUID accountId,
            final ProcessRequestDTO<ApplyDraftTransactionDTO> request) {
        return service.applyDraftTransaction(accountId, request);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> createReceiptTransaction(final UUID accountId,
            final CreateReceiptTransactionProcessRequestDTO request) {
        return service.createReceiptTransaction(accountId, request);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> attachReceipt(final UUID accountId,
            final AttachReceiptProcessRequestDTO request) {
        return service.attachReceipt(accountId, request);
    }
}
