package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteKanbanBoard extends ServiceTask {
    private final ProjectKanbanBoardsService kanbanBoardsService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final UUID boardId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        if (validateOnly) {
            try {
                kanbanBoardsService.read(projectSlug, boardId);
            } catch (final DataNotFoundException e) {
                throw new ProcessValidationError(e.getMessage());
            }
        }

        if (!validateOnly) {
            kanbanBoardsService.delete(projectSlug, boardId);
        }
    }
}
