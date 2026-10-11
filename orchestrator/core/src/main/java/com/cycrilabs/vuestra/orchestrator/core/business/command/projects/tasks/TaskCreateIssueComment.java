package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateRelatedEntityDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateIssueComment extends ServiceTask {
    private final CommentsService commentsService;
    private final ProjectIssuesService projectIssuesService;

    @Override
    protected void execute() throws Exception {
        final String slug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final String issueBid =
                getVariable(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, String.class);
        final CreateCommentDTO payload = generalVariableAccessor.getPayload(CreateCommentDTO.class);

        final IssueDTO issue = projectIssuesService.read(slug, issueBid);
        payload.setBusinessType(BusinessEntity.ISSUE.name());
        payload.setBusinessIdentifier(
                createCompoundBusinessIdentifier(slug, issue.getBusinessId()));
        payload.setCreator(generalVariableAccessor.getCreator());
        // relates the comment to the project to be able to query all comments of a project
        payload.setRelatedEntities(List.of(createProjectRelatedEntity(slug)));
        final CommentDTO comment = commentsService.create(payload);
        generalVariableAccessor.setProcessResult(comment);
    }

    private CreateRelatedEntityDTO createProjectRelatedEntity(final String projectSlug) {
        final CreateRelatedEntityDTO relatedEntity = new CreateRelatedEntityDTO();
        relatedEntity.setBusinessType(BusinessEntity.PROJECT.name());
        relatedEntity.setBusinessIdentifier(projectSlug);
        return relatedEntity;
    }

    private String createCompoundBusinessIdentifier(final String projectSlug,
            final String businessId) {
        return projectSlug + "#" + businessId;
    }
}
