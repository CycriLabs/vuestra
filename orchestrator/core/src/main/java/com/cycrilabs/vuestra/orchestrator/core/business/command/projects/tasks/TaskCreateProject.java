package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateProject extends ServiceTask {
    private final ProjectsService projectsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public void execute() {
        final CreateProjectPayloadDTO payload =
                generalVariableAccessor.getPayload(CreateProjectPayloadDTO.class);
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();

        if (!validateOnly) {
            final String issuePatternId =
                    getVariable(ProjectProcessConstants.ISSUE_PATTERN_IDENTIFIER, String.class);
            payload.getProject().setIssuePatternId(issuePatternId);
        }

        requestExecutionContext.setValidateOnly(validateOnly);
        payload.getProject().setCreator(generalVariableAccessor.getCreator());
        try {
            final ProjectDTO project = projectsService.create(payload.getProject());

            if (!validateOnly) {
                setVariable(ProcessConstants.PROCESS_RESULT, project);
            }
        } catch (final Exception e) {
            // TODO
        }
    }
}
