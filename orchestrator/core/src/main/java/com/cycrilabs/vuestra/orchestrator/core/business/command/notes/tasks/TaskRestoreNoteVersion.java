package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.RestoreNoteVersionProcess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskRestoreNoteVersion extends ServiceTask {
    private final NotesService notesService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UUID versionId = getVariable(RestoreNoteVersionProcess.VERSION_ID, UUID.class);

        if (validateOnly) {
            try {
                notesService.readVersion(id, versionId);
            } catch (final DataNotFoundException e) {
                throw new ProcessValidationError(MessageFormat.format(
                        "Version with ID \"{0}\" of note with ID \"{1}\" not found.", versionId,
                        id));
            }
        }

        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(notesService.restoreVersion(id, versionId));
        }
    }
}
