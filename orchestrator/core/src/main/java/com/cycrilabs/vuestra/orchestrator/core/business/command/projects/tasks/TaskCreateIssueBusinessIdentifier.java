package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.business.identifiers.api.identifiers.boundary.BusinessIdentifiersService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateIssueBusinessIdentifier extends ServiceTask {
    private final ProjectsService projectsService;
    private final BusinessIdentifiersService businessIdentifiersService;

    @Override
    protected void execute() {
        try {
            final String projectSlug =
                    getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
            final ProjectDTO project = projectsService.read(projectSlug, AccessContext.system());
            final String issueBid = businessIdentifiersService.create(project.getIssuePatternId());
            setVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid);
        } catch (final Exception e) {
            // TODO: Handle error
        }
    }
}
