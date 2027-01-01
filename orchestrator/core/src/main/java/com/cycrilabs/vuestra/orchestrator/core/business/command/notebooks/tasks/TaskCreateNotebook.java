package com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.tasks;

import java.text.MessageFormat;
import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notebooks.boundary.NotebooksService;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateNotebook extends ServiceTask {
    private final NotebooksService notebooksService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final CreateNotebookDTO payload =
                generalVariableAccessor.getPayload(CreateNotebookDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            // a notebook belongs to its creator
            if (authenticatedUser.getCreator() == null) {
                throw new ProcessValidationError("No person is connected to the login.");
            }

            if (payload.getParentId() != null) {
                try {
                    notebooksService.read(payload.getParentId());
                } catch (final DataNotFoundException e) {
                    throw new ProcessValidationError(MessageFormat.format(
                            "Notebook with ID \"{0}\" not found.", payload.getParentId()));
                }
            }
        }

        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(notebooksService.create(payload));
        }
    }
}
