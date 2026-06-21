package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.DeleteIssueRelationshipDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssueRelationshipsService;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteIssueRelationship extends ServiceTask {
    private final IssueRelationshipsService issueRelationshipsService;

    @Override
    protected void execute() throws Exception {
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String sourceIssueBid =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        final DeleteIssueRelationshipDTO payload =
                generalVariableAccessor.getPayload(DeleteIssueRelationshipDTO.class);
        try {
            issueRelationshipsService.delete(projectSlug, sourceIssueBid,
                    payload.getRelationshipId());
            // TODO adapt results
            setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(200));
        } catch (final Exception e) {
            setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(400));
        }
    }
}
