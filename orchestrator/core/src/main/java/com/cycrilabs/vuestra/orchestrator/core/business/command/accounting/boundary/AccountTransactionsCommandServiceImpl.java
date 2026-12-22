package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.nexus.api.permissions.AiNexusPermissions;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountTransactionsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.CreateReceiptTransactionProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.UpdateTransactionAttributesDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ApplyDraftTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.AttachReceiptProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateAccountTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateReceiptTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DiscardDraftTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ReceiptAttachmentController;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsCommandServiceImpl implements AccountTransactionsCommandService {
    private final AccountAccess accountAccess;
    private final ProcessStarter processStarter;
    private final ReceiptAttachmentController receiptAttachmentController;

    @Override
    public ProcessResponseDTO<TransactionDTO> create(final UUID accountId,
            final ProcessRequestDTO<CreateTransactionDTO> request) {
        accountAccess.requireAccount(accountId, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId)
        );
        return processStarter.startProcess(CreateAccountTransactionProcess.class, request,
                variables);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> update(final UUID accountId, final UUID id,
            final ProcessRequestDTO<UpdateTransactionAttributesDTO> request) {
        accountAccess.requireEntry(accountId, id, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.TRANSACTION_ID, id)
        );
        return processStarter.startProcess(UpdateTransactionProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> discardDraftTransaction(final UUID accountId,
            final ProcessRequestDTO<DiscardDraftTransactionDTO> request) {
        accountAccess.requireEntry(accountId, request.getData().getTransactionId(),
                Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.TRANSACTION_ID,
                        request.getData().getTransactionId())
        );
        return processStarter.startProcess(DiscardDraftTransactionProcess.class, request,
                variables);
    }

    @Override
    public ProcessResponseDTO<TransactionDTO> applyDraftTransaction(final UUID accountId,
            final ProcessRequestDTO<ApplyDraftTransactionDTO> request) {
        accountAccess.requireEntry(accountId, request.getData().getTransactionId(),
                Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.TRANSACTION_ID,
                        request.getData().getTransactionId())
        );
        return processStarter.startProcess(ApplyDraftTransactionProcess.class, request, variables);
    }

    @RolesAllowed(AiNexusPermissions.RECEIPTS_PARSE)
    @Override
    public ProcessResponseDTO<TransactionDTO> createReceiptTransaction(final UUID accountId,
            final CreateReceiptTransactionProcessRequestDTO request) {
        accountAccess.requireAccount(accountId, Permission.WRITE);
        final AttachmentDTO attachment =
                receiptAttachmentController.uploadReceipt(
                        request.getPayload().getData().getName(),
                        request.getPayload().getData().getMimeType(),
                        request.getAttachment());

        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, attachment.getId())
        );
        return processStarter.startProcess(CreateReceiptTransactionProcess.class,
                request.getPayload(), variables);
    }

    @RolesAllowed(AiNexusPermissions.RECEIPTS_PARSE)
    @Override
    public ProcessResponseDTO<TransactionDTO> attachReceipt(final UUID accountId,
            final AttachReceiptProcessRequestDTO request) {
        accountAccess.requireEntry(accountId,
                request.getPayload().getData().getTransactionId(), Permission.WRITE);
        final AttachmentDTO attachment =
                receiptAttachmentController.uploadReceipt(
                        request.getPayload().getData().getName(),
                        request.getPayload().getData().getMimeType(),
                        request.getAttachment());

        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, attachment.getId())
        );
        return processStarter.startProcess(AttachReceiptProcess.class,
                request.getPayload(), variables);
    }
}
