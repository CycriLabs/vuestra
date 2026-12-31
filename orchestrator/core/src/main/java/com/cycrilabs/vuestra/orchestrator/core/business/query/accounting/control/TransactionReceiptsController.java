package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control;

import java.io.OutputStream;
import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.entity.TransactionReceiptDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Receipts of transactions are linked to {@code ACCOUNTING/ACCOUNT_TRANSACTION/<transaction id>}.
 * Every operation checks that the transaction belongs to the account and requires
 * {@link Permission#READ} on the account.
 */
@RequiredArgsConstructor
@RequestScoped
public class TransactionReceiptsController {
    private final AccountAccess accountAccess;
    private final AttachmentsService attachmentsService;

    public ListDTO<TransactionReceiptDTO> list(final UUID accountId, final UUID transactionId) {
        accountAccess.requireEntry(accountId, transactionId, Permission.READ);
        final ListDTO<AttachmentDTO> attachments =
                attachmentsService.find(AttachmentsFilterRequestDTO.builder()
                        .businessModule(BusinessModule.ACCOUNTING.name())
                        .businessType(BusinessEntity.ACCOUNT_TRANSACTION.name())
                        .businessIdentifier(transactionId.toString())
                        .excludeDeleted(true)
                        .build());
        final List<TransactionReceiptDTO> data = attachments.getData()
                .stream()
                .map(TransactionReceiptsController::toDTO)
                .toList();
        return new ListDTO<>(data, attachments.getMeta().getTotalCount());
    }

    public TransactionReceiptDTO read(final UUID accountId, final UUID transactionId,
            final UUID attachmentId) throws DataNotFoundException {
        return toDTO(load(accountId, transactionId, attachmentId));
    }

    public void stream(final UUID accountId, final UUID transactionId, final UUID attachmentId,
            final OutputStream outputStream) throws DataNotFoundException {
        load(accountId, transactionId, attachmentId);
        attachmentsService.getAttachmentStream(attachmentId, outputStream);
    }

    private AttachmentDTO load(final UUID accountId, final UUID transactionId,
            final UUID attachmentId) throws DataNotFoundException {
        accountAccess.requireEntry(accountId, transactionId, Permission.READ);
        final AttachmentDTO attachment = attachmentsService.loadAttachment(attachmentId);
        if (!isReceiptOf(attachment, transactionId)) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No receipt with given ID \"{0}\" found", attachmentId));
        }
        return attachment;
    }

    /**
     * Whether the attachment is linked to the transaction and not deleted, so attachments cannot
     * be reached through another transaction.
     */
    static boolean isReceiptOf(final AttachmentDTO attachment, final UUID transactionId) {
        return attachment.getStatus() != AttachmentStatus.DELETED
                && attachment.getEntityLinks()
                .stream()
                .anyMatch(link ->
                        BusinessModule.ACCOUNTING.name().equals(link.getBusinessModule())
                                && BusinessEntity.ACCOUNT_TRANSACTION.name()
                                .equals(link.getBusinessType())
                                && transactionId.toString()
                                .equals(link.getBusinessIdentifier()));
    }

    static TransactionReceiptDTO toDTO(final AttachmentDTO attachment) {
        final TransactionReceiptDTO dto = new TransactionReceiptDTO();
        dto.setId(attachment.getId());
        dto.setDisplayName(attachment.getDisplayName());
        dto.setOriginalName(attachment.getOriginalName());
        dto.setMimeType(attachment.getFileType());
        dto.setSize(attachment.getSize());
        dto.setCreator(attachment.getCreator());
        dto.setCreated(attachment.getCreated());
        return dto;
    }
}
