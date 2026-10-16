package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;

public interface ProjectKanbanBoardsCommandService {
    ProcessResponseDTO<KanbanBoardDTO> create(@NotNull final String projectSlug,
            @NotNull @Valid final ProcessRequestDTO<CreateKanbanBoardDTO> request);

    ProcessResponseDTO<Void> update(@NotNull final String projectSlug,
            @NotNull final UUID boardId,
            @NotNull @Valid final ProcessRequestDTO<UpdateKanbanBoardDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final String projectSlug,
            @NotNull final UUID boardId);
}
