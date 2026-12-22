package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectKanbanBoardsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateKanbanBoardProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteKanbanBoardProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateKanbanBoardProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectKanbanBoardsCommandServiceImpl implements ProjectKanbanBoardsCommandService {
    private final ProjectAccess projectAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<KanbanBoardDTO> create(final String projectSlug,
            final ProcessRequestDTO<CreateKanbanBoardDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables =
                Map.of(ProjectProcessConstants.PROJECT_SLUG, projectSlug);
        return processStarter.startProcess(CreateKanbanBoardProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> update(final String projectSlug, final UUID boardId,
            final ProcessRequestDTO<UpdateKanbanBoardDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, projectSlug),
                Map.entry(ProcessConstants.ENTITY_ID, boardId)
        );
        return processStarter.startProcess(UpdateKanbanBoardProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final String projectSlug, final UUID boardId) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, projectSlug),
                Map.entry(ProcessConstants.ENTITY_ID, boardId)
        );
        return processStarter.startProcess(DeleteKanbanBoardProcess.class, variables);
    }
}
