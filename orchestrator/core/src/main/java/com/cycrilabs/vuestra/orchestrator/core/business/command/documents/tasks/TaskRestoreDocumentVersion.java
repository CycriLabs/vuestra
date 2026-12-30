package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentLookup;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.RestoreDocumentVersionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.RestoreDocumentVersionValidator;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Makes the content of a previous version of a document current again, as a new version.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskRestoreDocumentVersion extends ServiceTask {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentsService attachmentsService;
    private final DocumentLookup documentLookup;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final int version =
                getVariable(RestoreDocumentVersionProcess.VERSION, Integer.class).intValue();

        if (validateOnly) {
            final AttachmentDTO document = documentLookup.find(id)
                    .orElseThrow(() -> new ProcessValidationError(
                            MessageFormat.format("Document with ID \"{0}\" not found.", id)));
            RestoreDocumentVersionValidator.validate(document, version,
                    attachmentsService.readVersions(id));
        }

        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(attachmentsService.restoreVersion(id,
                    version, authenticatedUser.getEmail()));
        }
    }
}
