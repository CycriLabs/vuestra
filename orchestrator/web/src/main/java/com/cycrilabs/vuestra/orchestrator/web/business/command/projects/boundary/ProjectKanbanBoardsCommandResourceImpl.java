package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectKanbanBoardsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectKanbanBoardsCommandResource;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectKanbanBoardsCommandResourceImpl implements ProjectKanbanBoardsCommandResource {
    private final ProjectKanbanBoardsCommandService service;

    @Override
    public ProcessResponseDTO<KanbanBoardDTO> create(final String projectSlug,
            final ProcessRequestDTO<CreateKanbanBoardDTO> request) {
        return service.create(projectSlug, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final String projectSlug,
            final UUID boardId, final ProcessRequestDTO<UpdateKanbanBoardDTO> request) {
        return service.update(projectSlug, boardId, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final String projectSlug, final UUID boardId) {
        return service.delete(projectSlug, boardId);
    }
}
