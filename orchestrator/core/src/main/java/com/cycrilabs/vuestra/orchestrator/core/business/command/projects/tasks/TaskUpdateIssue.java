package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateIssue extends ServiceTask {
    private final ProjectIssuesService projectIssuesService;

    @Override
    public void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String businessId =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        final UpdateIssueDTO payload = generalVariableAccessor.getPayload(UpdateIssueDTO.class);

        if (!validateOnly) {
            try {
                projectIssuesService.update(projectSlug, businessId, payload);
                // TODO: adapt results
                setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(200));
            } catch (final Exception e)   {
                setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
            }
        }
    }
}
