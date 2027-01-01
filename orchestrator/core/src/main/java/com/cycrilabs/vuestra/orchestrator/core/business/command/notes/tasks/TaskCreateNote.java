package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateNote extends ServiceTask {
    private final NotesService notesService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final CreateNoteDTO payload = generalVariableAccessor.getPayload(CreateNoteDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            // a standalone note belongs to its creator
            if (payload.getBusinessModule() == null && authenticatedUser.getCreator() == null) {
                throw new ProcessValidationError("No person is connected to the login.");
            }
        }

        if (!validateOnly) {
            final NoteDTO note = notesService.create(payload);
            generalVariableAccessor.setProcessResult(note);
        }
    }
}
