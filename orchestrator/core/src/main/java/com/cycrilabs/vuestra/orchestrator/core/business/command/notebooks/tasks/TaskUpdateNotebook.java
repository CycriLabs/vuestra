package com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.notes.api.notebooks.boundary.NotebooksService;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateNotebook extends ServiceTask {
    private final NotebooksService notebooksService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateNotebookDTO payload =
                generalVariableAccessor.getPayload(UpdateNotebookDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }

            try {
                notebooksService.read(id);
            } catch (final DataNotFoundException e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Notebook with ID \"{0}\" not found.", id));
            }

            if (!payload.isClearParent() && payload.getParentId() != null) {
                final boolean validParent;
                try {
                    validParent = notebooksService.isValidParent(id, payload.getParentId());
                } catch (final DataNotFoundException e) {
                    throw new ProcessValidationError(MessageFormat.format(
                            "Notebook with ID \"{0}\" not found.", payload.getParentId()));
                }
                if (!validParent) {
                    throw new ProcessValidationError(
                            "A notebook cannot be moved into itself or one of its children.");
                }
            }
        }

        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(notebooksService.update(id, payload));
        }
    }
}
