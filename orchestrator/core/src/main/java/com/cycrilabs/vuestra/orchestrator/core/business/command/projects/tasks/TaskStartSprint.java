package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.sprints.boundary.ProjectSprintsService;
import com.cycrilabs.vuestra.projects.api.sprints.entity.InvalidSprintException;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskStartSprint extends ServiceTask {
    private final ProjectSprintsService sprintsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final UUID sprintId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final StartSprintDTO payload = generalVariableAccessor.getPayload(StartSprintDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        // the process reports only errors of the validating task to the caller, so the start is
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        try {
            final SprintDTO sprint = sprintsService.start(projectSlug, sprintId, payload);
            if (!validateOnly) {
                generalVariableAccessor.setProcessResult(sprint);
            }
        } catch (final DataNotFoundException | InvalidSprintException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
