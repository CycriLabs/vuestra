package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsService;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateKanbanBoard extends ServiceTask {
    private final ProjectKanbanBoardsService kanbanBoardsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final CreateKanbanBoardDTO payload =
                generalVariableAccessor.getPayload(CreateKanbanBoardDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        // the process reports only errors of the validating task to the caller, so the board is
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        try {
            final KanbanBoardDTO board = kanbanBoardsService.create(projectSlug, payload);
            if (!validateOnly) {
                generalVariableAccessor.setProcessResult(board);
            }
        } catch (final DataNotFoundException | InvalidKanbanBoardException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
