package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;

/**
 * Documents are attachments of the business module {@link BusinessModule#DOCUMENTS}.
 */
public final class DocumentConstants {
    public static final String BUSINESS_TYPE = "DOCUMENT";
    /**
     * Maximum size of a document in bytes (100 MB).
     */
    public static final long MAX_SIZE = 100L * 1024 * 1024;

    private DocumentConstants() {
    }

    public static boolean isDocument(final AttachmentDTO attachment) {
        return BusinessModule.DOCUMENTS.name().equals(attachment.getBusinessModule());
    }
}
