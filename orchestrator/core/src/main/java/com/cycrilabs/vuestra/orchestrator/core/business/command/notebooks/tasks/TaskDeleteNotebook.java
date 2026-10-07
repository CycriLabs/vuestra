package com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.notes.api.notebooks.boundary.NotebooksService;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteNotebook extends ServiceTask {
    private final NotebooksService notebooksService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        if (validateOnly) {
            try {
                notebooksService.read(id);
            } catch (final DataNotFoundException e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Notebook with ID \"{0}\" not found.", id));
            }
        }

        if (!validateOnly) {
            notebooksService.delete(id);
        }
    }
}
