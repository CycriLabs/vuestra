package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.InvalidIssueRankException;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskRankIssue extends ServiceTask {
    private final ProjectIssuesService projectIssuesService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String businessId =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        final RankIssueDTO payload = generalVariableAccessor.getPayload(RankIssueDTO.class);

        // the process reports only errors of the validating task to the caller, so the request
        // is also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        try {
            projectIssuesService.rank(projectSlug, businessId, payload);
        } catch (final DataNotFoundException | InvalidIssueRankException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
