package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentEntityLinkDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;

class TransactionReceiptsControllerTest {
    private static final UUID TRANSACTION = UUID.randomUUID();

    private static AttachmentDTO attachment(final AttachmentStatus status,
            final String businessModule, final String businessType, final UUID identifier) {
        final AttachmentEntityLinkDTO link = new AttachmentEntityLinkDTO();
        link.setBusinessModule(businessModule);
        link.setBusinessType(businessType);
        link.setBusinessIdentifier(identifier.toString());
        final AttachmentDTO attachment = new AttachmentDTO();
        attachment.setStatus(status);
        attachment.setEntityLinks(List.of(link));
        return attachment;
    }

    private static boolean isReceipt(final AttachmentDTO attachment) {
        return TransactionReceiptsController.isReceiptOf(attachment, TRANSACTION);
    }

    @Test
    void aLinkedAttachmentIsAReceipt() {
        assertThat(isReceipt(attachment(AttachmentStatus.PUBLISHED, "ACCOUNTING",
                "ACCOUNT_TRANSACTION", TRANSACTION))).isTrue();
    }

    @Test
    void aDeletedAttachmentIsNoReceipt() {
        assertThat(isReceipt(attachment(AttachmentStatus.DELETED, "ACCOUNTING",
                "ACCOUNT_TRANSACTION", TRANSACTION))).isFalse();
    }

    @Test
    void attachmentsOfOtherEntitiesAreNoReceipts() {
        assertThat(isReceipt(attachment(AttachmentStatus.PUBLISHED, "ACCOUNTING",
                "ACCOUNT_TRANSACTION", UUID.randomUUID()))).isFalse();
        assertThat(isReceipt(attachment(AttachmentStatus.PUBLISHED, "ACCOUNTING", "ACCOUNT",
                TRANSACTION))).isFalse();
        assertThat(isReceipt(attachment(AttachmentStatus.PUBLISHED, "PROJECTS",
                "ACCOUNT_TRANSACTION", TRANSACTION))).isFalse();
        assertThat(isReceipt(new AttachmentDTO())).isFalse();
    }
}
