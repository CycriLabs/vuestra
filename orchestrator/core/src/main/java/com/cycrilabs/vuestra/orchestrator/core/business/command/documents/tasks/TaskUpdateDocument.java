package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.folders.boundary.DocumentFoldersService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentLookup;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateDocument extends ServiceTask {
    private final AttachmentsService attachmentsService;
    private final DocumentFoldersService foldersService;
    private final DocumentLookup documentLookup;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateDocumentDTO payload =
                generalVariableAccessor.getPayload(UpdateDocumentDTO.class);
        final AttachmentDTO document = documentLookup.find(id)
                .orElseThrow(() -> new ProcessValidationError(
                        MessageFormat.format("Document with ID \"{0}\" not found.", id)));
        final boolean statusChanged =
                payload.getStatus() != null && payload.getStatus() != document.getStatus();

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            if (payload.getDisplayName() != null && payload.getDisplayName().isBlank()) {
                throw new ProcessValidationError("The name of a document must not be blank.");
            }
            if (!payload.isClearFolder() && payload.getFolderId() != null) {
                try {
                    foldersService.read(payload.getFolderId());
                } catch (final DataNotFoundException e) {
                    throw new ProcessValidationError(MessageFormat.format(
                            "Folder with ID \"{0}\" not found.", payload.getFolderId()));
                }
            }
            if (statusChanged
                    && !attachmentsService.isValidStatusTransition(id, payload.getStatus())) {
                throw new ProcessValidationError(MessageFormat.format(
                        "A document cannot change from {0} to {1}.", document.getStatus(),
                        payload.getStatus()));
            }
        }

        if (!validateOnly) {
            final UpdateAttachmentDTO update = new UpdateAttachmentDTO();
            update.setDisplayName(payload.getDisplayName() == null
                                  ? null
                                  : payload.getDisplayName().trim());
            update.setDescription(payload.getDescription());
            update.setDocumentType(payload.getDocumentType());
            update.setClearDocumentType(payload.isClearDocumentType());
            update.setTags(payload.getTags());
            update.setFolderId(payload.getFolderId());
            update.setClearFolder(payload.isClearFolder());
            update.setStatus(statusChanged ? payload.getStatus() : null);
            generalVariableAccessor.setProcessResult(
                    attachmentsService.updateMetadata(id, update));
        }
    }
}
