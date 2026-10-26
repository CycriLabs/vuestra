package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentLookup;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Moves a document to the trash; its content is kept.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteDocument extends ServiceTask {
    private final AttachmentsService attachmentsService;
    private final DocumentLookup documentLookup;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        if (validateOnly && documentLookup.find(id).isEmpty()) {
            throw new ProcessValidationError(
                    MessageFormat.format("Document with ID \"{0}\" not found.", id));
        }

        if (!validateOnly) {
            attachmentsService.delete(id);
        }
    }
}
