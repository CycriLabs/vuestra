package com.cycrilabs.vuestra.orchestrator.api.business.command.notes.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity.UploadNoteAssetProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface NotesCommandService {
    ProcessResponseDTO<NoteDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateNoteDTO> request);

    ProcessResponseDTO<NoteDTO> update(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateNoteDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final UUID id);

    /**
     * Records a visit of the current user on the note. Lightweight command without process.
     */
    ProcessResponseDTO<Void> visit(@NotNull final UUID id) throws DataNotFoundException;

    ProcessResponseDTO<NoteVersionSummaryDTO> createVersion(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<CreateNoteVersionDTO> request);

    ProcessResponseDTO<NoteDTO> restoreVersion(@NotNull final UUID id,
            @NotNull final UUID versionId);

    /**
     * Stores a file for the note. Lightweight command without process.
     */
    ProcessResponseDTO<NoteAssetDTO> uploadAsset(@NotNull final UUID id,
            @NotNull final UploadNoteAssetProcessRequestDTO request) throws DataNotFoundException;
}
