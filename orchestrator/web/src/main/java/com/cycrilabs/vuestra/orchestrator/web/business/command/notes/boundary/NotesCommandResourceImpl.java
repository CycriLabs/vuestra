package com.cycrilabs.vuestra.orchestrator.web.business.command.notes.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.boundary.NotesCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notes.boundary.NotesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notes.entity.UploadNoteAssetProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.UploadedFiles;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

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

    @Override
    public ProcessResponseDTO<Void> visit(final UUID id) {
        try {
            return service.visit(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ProcessResponseDTO<NoteVersionSummaryDTO> createVersion(final UUID id,
            final ProcessRequestDTO<CreateNoteVersionDTO> request) {
        return service.createVersion(id, request);
    }

    @Override
    public ProcessResponseDTO<NoteDTO> restoreVersion(final UUID id, final UUID versionId) {
        return service.restoreVersion(id, versionId);
    }

    @Override
    public ProcessResponseDTO<NoteAssetDTO> uploadAsset(final UUID id,
            final UploadNoteAssetProcessRequestDTO payload) {
        final var request =
                new com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity.UploadNoteAssetProcessRequestDTO();
        request.setFile(UploadedFiles.of(payload.getFile()));
        request.setPayload(payload.getPayload());
        try {
            return service.uploadAsset(id, request);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
