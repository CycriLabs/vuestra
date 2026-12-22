package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssueCommentsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueCommentsQueryServiceImpl implements ProjectIssueCommentsQueryService {
    private final ProjectAccess projectAccess;
    private final ProjectIssuesService projectIssuesService;
    private final CommentsService commentsService;

    @Override
    public ListDTO<CommentDTO> read(final String projectSlug, final String businessId,
            final CommentRequestDTO listRequestParamDTO) throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        final IssueDTO issue = projectIssuesService.read(projectSlug, businessId);
        listRequestParamDTO.setBusinessType(BusinessEntity.ISSUE.name());
        listRequestParamDTO.setBusinessIdentifier(
                createCompoundBusinessIdentifier(projectSlug, issue.getBusinessId()));
        return commentsService.read(listRequestParamDTO);
    }

    private String createCompoundBusinessIdentifier(final String projectSlug,
            final String businessId) {
        return projectSlug + "#" + businessId;
    }
}
