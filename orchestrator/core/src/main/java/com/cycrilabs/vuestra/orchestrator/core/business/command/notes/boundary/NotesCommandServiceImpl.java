package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.boundary.NotesCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity.UploadNoteAssetProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.CreateNoteProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.CreateNoteVersionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.DeleteNoteProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.NoteAssetUploadController;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.RestoreNoteVersionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.UpdateNoteProcess;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class NotesCommandServiceImpl implements NotesCommandService {
    private final ProcessStarter processStarter;
    private final NotesService notesService;
    private final NoteAssetUploadController assetUploadController;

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

    @Override
    public ProcessResponseDTO<Void> visit(final UUID id) throws DataNotFoundException {
        notesService.visit(id);
        return createResponse(null);
    }

    @Override
    public ProcessResponseDTO<NoteVersionSummaryDTO> createVersion(final UUID id,
            final ProcessRequestDTO<CreateNoteVersionDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(CreateNoteVersionProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<NoteDTO> restoreVersion(final UUID id, final UUID versionId) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id),
                Map.entry(RestoreNoteVersionProcess.VERSION_ID, versionId)
        );
        return processStarter.startProcess(RestoreNoteVersionProcess.class, variables);
    }

    @Override
    public ProcessResponseDTO<NoteAssetDTO> uploadAsset(final UUID id,
            final UploadNoteAssetProcessRequestDTO request) throws DataNotFoundException {
        final NoteAssetDTO asset = assetUploadController.upload(id,
                request.getPayload() == null ? null : request.getPayload().getData(),
                request.getFile());
        return createResponse(asset);
    }

    private static <T> ProcessResponseDTO<T> createResponse(final T data) {
        final ProcessResponseDTO<T> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(data);
        return response;
    }
}
