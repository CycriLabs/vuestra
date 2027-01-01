package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.nexus.api.permissions.AiNexusPermissions;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountTransactionsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.UpdateTransactionAttributesDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ApplyDraftTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.AttachReceiptProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateAccountTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateReceiptTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DiscardDraftTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ReceiptAttachmentController;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateDraftTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateTransactionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsCommandServiceImpl implements AccountTransactionsCommandService {
    private final AccountAccess accountAccess;
    private final ProcessStarter processStarter;
    private final ReceiptAttachmentController receiptAttachmentController;
    private final Validator validator;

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

    @Override
    public ProcessResponseDTO<TransactionDTO> updateDraftTransaction(final UUID accountId,
            final ProcessRequestDTO<UpdateDraftTransactionDTO> request) {
        // @Valid does not reach the data of a process request, and the access check already needs
        // the transaction ID
        final Set<ConstraintViolation<UpdateDraftTransactionDTO>> violations =
                validator.validate(request.getData());
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        accountAccess.requireEntry(accountId, request.getData().getTransactionId(),
                Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.TRANSACTION_ID,
                        request.getData().getTransactionId())
        );
        return processStarter.startProcess(UpdateDraftTransactionProcess.class, request,
                variables);
    }

    @RolesAllowed(AiNexusPermissions.RECEIPTS_PARSE)
    @Override
    public ProcessResponseDTO<TransactionDTO> createReceiptTransaction(final UUID accountId,
            final UploadedFile receipt) {
        accountAccess.requireAccount(accountId, Permission.WRITE);
        final AttachmentDTO attachment = receiptAttachmentController.uploadReceipt(receipt);

        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, attachment.getId())
        );
        return processStarter.startProcess(CreateReceiptTransactionProcess.class, variables);
    }

    @RolesAllowed(AiNexusPermissions.RECEIPTS_PARSE)
    @Override
    public ProcessResponseDTO<TransactionDTO> attachReceipt(final UUID accountId,
            final AttachReceiptProcessRequestDTO request) {
        if (request.getPayload() == null || request.getPayload().getData() == null
                || request.getPayload().getData().getTransactionId() == null) {
            throw new BadRequestException("A transaction ID is required");
        }
        accountAccess.requireEntry(accountId,
                request.getPayload().getData().getTransactionId(), Permission.WRITE);
        final AttachmentDTO attachment =
                receiptAttachmentController.uploadReceipt(request.getReceipt());

        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, attachment.getId())
        );
        return processStarter.startProcess(AttachReceiptProcess.class,
                request.getPayload(), variables);
    }
}
