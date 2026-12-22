package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.text.MessageFormat;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.IssueSprintValidator;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateIssue extends ServiceTask {
    private final ProjectsService projectsService;
    private final ProjectIssuesService projectIssuesService;
    private final IssueSprintValidator issueSprintValidator;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        if (validateOnly) {
            try {
                final ProjectDTO project =
                        projectsService.read(projectSlug, AccessContext.system());
                if (project.getIssuePatternId() == null) {
                    throw new ProcessValidationError(MessageFormat.format(
                                    "Project \"{0}\" has no defined business identifiers pattern.",
                                    project.getTitle()));
                }
            } catch (final DataNotFoundException e) {
                // TODO: Handle project not found error
            }
            final CreateIssueDTO payload = generalVariableAccessor.getPayload(CreateIssueDTO.class);
            issueSprintValidator.validate(projectSlug, payload.getSprintId(), null);
        }

        if (!validateOnly) {
            final String issueBid =
                    getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
            final CreateIssueDTO payload = generalVariableAccessor.getPayload(CreateIssueDTO.class);
            payload.setBusinessId(issueBid);
            payload.setCreator(generalVariableAccessor.getCreator());
            try {
                final IssueDTO issue = projectIssuesService.create(projectSlug, payload);
                generalVariableAccessor.setProcessResult(issue);
            } catch (final DataNotFoundException e) {
                //TODO
            }
        }
    }
}
