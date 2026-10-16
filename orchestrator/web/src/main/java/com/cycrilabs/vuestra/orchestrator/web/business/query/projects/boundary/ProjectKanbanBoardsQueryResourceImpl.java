package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectKanbanBoardsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectKanbanBoardsQueryResource;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectKanbanBoardsQueryResourceImpl implements ProjectKanbanBoardsQueryResource {
    private final ProjectKanbanBoardsQueryService service;

    @Override
    public ListDTO<KanbanBoardDTO> read(final String projectSlug,
            final ListRequestParamDTO requestParams) {
        return service.read(projectSlug, ListRequestParamMapper.toPageRequest(requestParams));
    }

    @Override
    public KanbanBoardDTO read(final String projectSlug, final UUID boardId) {
        try {
            return service.read(projectSlug, boardId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public KanbanBoardIssuesDTO readIssues(final String projectSlug, final UUID boardId) {
        try {
            return service.readIssues(projectSlug, boardId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidKanbanBoardException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
