package com.cycrilabs.vuestra.orchestrator.api.business.command.notes.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;

public interface NotesCommandService {
    ProcessResponseDTO<NoteDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateNoteDTO> request);

    ProcessResponseDTO<NoteDTO> update(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateNoteDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final UUID id);
}
