package com.cycrilabs.vuestra.projects.web.kanban.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsService;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.client.rest.kanban.boundary.ProjectKanbanBoardsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectKanbanBoardsResourceImpl implements ProjectKanbanBoardsResource {
    private final ProjectKanbanBoardsService controller;

    @Override
    public KanbanBoardDTO create(final String projectSlug, final CreateKanbanBoardDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            return controller.create(projectSlug, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidKanbanBoardException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<KanbanBoardDTO> read(final String projectSlug,
            final ListRequestParamDTO requestParams) {
        return controller.read(projectSlug, ListRequestParamMapper.toPageRequest(requestParams));
    }

    @Override
    public KanbanBoardDTO read(final String projectSlug, final UUID boardId) {
        try {
            return controller.read(projectSlug, boardId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public KanbanBoardIssuesDTO readIssues(final String projectSlug, final UUID boardId) {
        try {
            return controller.readIssues(projectSlug, boardId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidKanbanBoardException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response update(final String projectSlug, final UUID boardId,
            final UpdateKanbanBoardDTO payload, final ExecutionParamDTO executionParams) {
        try {
            controller.update(projectSlug, boardId, payload);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidKanbanBoardException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response delete(final String projectSlug, final UUID boardId) {
        try {
            controller.delete(projectSlug, boardId);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
