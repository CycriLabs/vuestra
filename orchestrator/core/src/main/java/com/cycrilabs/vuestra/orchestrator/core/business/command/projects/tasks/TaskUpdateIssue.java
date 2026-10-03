package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateIssue extends ServiceTask {
    private final ProjectIssuesService projectIssuesService;

    @Override
    public void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String businessId =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        final UpdateIssueDTO payload = generalVariableAccessor.getPayload(UpdateIssueDTO.class);

        if (!validateOnly) {
            try {
                projectIssuesService.update(projectSlug, businessId, payload);
            } catch (final BadRequestException e) {
                throw new ProcessValidationError(e.getMessage());
            }
        }
    }
}
