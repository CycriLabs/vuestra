package com.cycrilabs.vuestra.orchestrator.api.business.command.notebooks.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;

public interface NotebooksCommandService {
    ProcessResponseDTO<NotebookDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateNotebookDTO> request);

    ProcessResponseDTO<NotebookDTO> update(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateNotebookDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final UUID id);
}
