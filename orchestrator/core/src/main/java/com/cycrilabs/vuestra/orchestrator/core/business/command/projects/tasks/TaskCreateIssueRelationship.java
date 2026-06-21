package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssueRelationshipsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateIssueRelationship extends ServiceTask {
    private final IssueRelationshipsService issueRelationshipsService;

    @Override
    protected void execute() throws Exception {
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String sourceIssueBid =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        final CreateIssueRelationshipDTO payload =
                generalVariableAccessor.getPayload(CreateIssueRelationshipDTO.class);
        final IssueRelationshipDTO relationship = issueRelationshipsService
                .create(projectSlug, sourceIssueBid, payload);
        generalVariableAccessor.setProcessResult(relationship);
    }
}
