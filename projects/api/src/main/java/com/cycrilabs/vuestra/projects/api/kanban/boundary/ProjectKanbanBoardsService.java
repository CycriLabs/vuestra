package com.cycrilabs.vuestra.projects.api.kanban.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectKanbanBoardsService {
    KanbanBoardDTO create(@NotNull String projectSlug, @NotNull CreateKanbanBoardDTO payload)
            throws DataNotFoundException;

    ListDTO<KanbanBoardDTO> read(@NotNull String projectSlug,
            @NotNull PageRequestDTO requestParams);

    KanbanBoardDTO read(@NotNull String projectSlug, @NotNull UUID boardId)
            throws DataNotFoundException;

    KanbanBoardIssuesDTO readIssues(@NotNull String projectSlug, @NotNull UUID boardId)
            throws DataNotFoundException;

    void update(@NotNull String projectSlug, @NotNull UUID boardId,
            @NotNull UpdateKanbanBoardDTO payload) throws DataNotFoundException;

    void delete(@NotNull String projectSlug, @NotNull UUID boardId) throws DataNotFoundException;
}
