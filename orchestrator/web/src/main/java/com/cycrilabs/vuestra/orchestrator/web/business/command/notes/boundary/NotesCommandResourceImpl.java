package com.cycrilabs.vuestra.orchestrator.web.business.command.notes.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.boundary.NotesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notes.boundary.NotesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class NotesCommandResourceImpl implements NotesCommandResource {
    private final NotesCommandService service;

    @Override
    public ProcessResponseDTO<NoteDTO> create(final ProcessRequestDTO<CreateNoteDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<NoteDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateNoteDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        return service.delete(id);
    }
}
