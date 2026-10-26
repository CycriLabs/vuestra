package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.tasks;

import java.text.MessageFormat;
import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.folders.boundary.DocumentFoldersService;
import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateDocumentFolder extends ServiceTask {
    private final DocumentFoldersService foldersService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final CreateDocumentFolderDTO payload =
                generalVariableAccessor.getPayload(CreateDocumentFolderDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }

            if (payload.getParentId() != null) {
                try {
                    foldersService.read(payload.getParentId());
                } catch (final DataNotFoundException e) {
                    throw new ProcessValidationError(MessageFormat.format(
                            "Folder with ID \"{0}\" not found.", payload.getParentId()));
                }
            }
        }

        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(foldersService.create(payload));
        }
    }
}
