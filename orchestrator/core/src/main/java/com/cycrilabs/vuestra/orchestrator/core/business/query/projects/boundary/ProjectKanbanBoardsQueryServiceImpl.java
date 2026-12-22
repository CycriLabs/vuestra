package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectKanbanBoardsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsService;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectKanbanBoardsQueryServiceImpl implements ProjectKanbanBoardsQueryService {
    private final ProjectAccess projectAccess;
    private final ProjectKanbanBoardsService service;

    @Override
    public ListDTO<KanbanBoardDTO> read(final String projectSlug,
            final PageRequestDTO requestParams) {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, requestParams);
    }

    @Override
    public KanbanBoardDTO read(final String projectSlug, final UUID boardId)
            throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, boardId);
    }

    @Override
    public KanbanBoardIssuesDTO readIssues(final String projectSlug, final UUID boardId)
            throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.readIssues(projectSlug, boardId);
    }
}
