package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.folders.boundary.DocumentFoldersService;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateDocumentFolder extends ServiceTask {
    private final DocumentFoldersService foldersService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateDocumentFolderDTO payload =
                generalVariableAccessor.getPayload(UpdateDocumentFolderDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }

            try {
                foldersService.read(id);
            } catch (final DataNotFoundException e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Folder with ID \"{0}\" not found.", id));
            }

            if (!payload.isClearParent() && payload.getParentId() != null) {
                final boolean validParent;
                try {
                    validParent = foldersService.isValidParent(id, payload.getParentId());
                } catch (final DataNotFoundException e) {
                    throw new ProcessValidationError(MessageFormat.format(
                            "Folder with ID \"{0}\" not found.", payload.getParentId()));
                }
                if (!validParent) {
                    throw new ProcessValidationError(
                            "A folder cannot be moved into itself or one of its subfolders.");
                }
            }
        }

        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(foldersService.update(id, payload));
        }
    }
}
