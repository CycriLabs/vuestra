package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.boundary.NotesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.CreateNoteProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.DeleteNoteProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.UpdateNoteProcess;

@RequiredArgsConstructor
@RequestScoped
public class NotesCommandServiceImpl implements NotesCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<NoteDTO> create(final ProcessRequestDTO<CreateNoteDTO> request) {
        return processStarter.startProcess(CreateNoteProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<NoteDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateNoteDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateNoteProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(DeleteNoteProcess.class, variables);
    }
}
