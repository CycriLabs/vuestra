package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectKanbanBoardsQueryService {
    ListDTO<KanbanBoardDTO> read(@NotNull final String projectSlug,
            @NotNull final PageRequestDTO requestParams);

    KanbanBoardDTO read(@NotNull final String projectSlug, @NotNull final UUID boardId)
            throws DataNotFoundException;

    KanbanBoardIssuesDTO readIssues(@NotNull final String projectSlug,
            @NotNull final UUID boardId) throws DataNotFoundException;
}
