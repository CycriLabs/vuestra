package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import java.text.MessageFormat;
import java.util.Collection;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;

/**
 * Checks whether a previous version of a document can be made current again.
 */
public final class RestoreDocumentVersionValidator {
    private RestoreDocumentVersionValidator() {
    }

    /**
     * Fails with a {@link ProcessValidationError} if the document is in the trash or does not have
     * the given previous version.
     */
    public static void validate(final AttachmentDTO document, final int version,
            final Collection<AttachmentVersionDTO> previousVersions) {
        if (document.getStatus() == AttachmentStatus.DELETED) {
            throw new ProcessValidationError(
                    "A version of a document in the trash cannot be restored.");
        }
        if (previousVersions.stream().noneMatch(previous -> previous.getVersion() == version)) {
            throw new ProcessValidationError(MessageFormat.format(
                    "Document with ID \"{0}\" has no previous version {1}.", document.getId(),
                    String.valueOf(version)));
        }
    }
}
