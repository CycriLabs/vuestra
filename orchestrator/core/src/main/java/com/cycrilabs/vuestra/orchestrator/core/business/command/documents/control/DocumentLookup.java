package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.DocumentConstants;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Finds documents, i.e. attachments of the documents module.
 */
@RequiredArgsConstructor
@RequestScoped
public class DocumentLookup {
    private final AttachmentsService attachmentsService;

    /**
     * @return the document, empty if there is no attachment with the given ID or it is not a
     *         document
     */
    public Optional<AttachmentDTO> find(final UUID id) {
        try {
            return Optional.of(attachmentsService.loadAttachment(id))
                    .filter(DocumentConstants::isDocument);
        } catch (final DataNotFoundException e) {
            return Optional.empty();
        }
    }
}
