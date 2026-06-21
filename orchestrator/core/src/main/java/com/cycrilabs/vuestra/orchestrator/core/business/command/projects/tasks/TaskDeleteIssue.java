package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteIssue extends ServiceTask {
    private final ProjectIssuesService projectIssuesService;

    @Override
    protected void execute() throws Exception {
        final String slug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String issueBid =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        try {
            projectIssuesService.delete(slug, issueBid);
            // TODO: adapt results
            setVariable(ProcessConstants.PROCESS_RESULT,
                    Integer.valueOf(Response.Status.OK.getStatusCode()));
        } catch (final Exception e) {
            setVariable(ProcessConstants.PROCESS_RESULT,
                    Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
        }
    }
}
