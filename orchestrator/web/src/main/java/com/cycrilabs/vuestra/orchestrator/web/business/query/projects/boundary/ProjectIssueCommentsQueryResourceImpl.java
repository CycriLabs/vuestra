package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.client.rest.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssuesQueryService;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectIssueCommentsQueryResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueCommentsQueryResourceImpl implements ProjectIssueCommentsQueryResource {
    private final ProjectIssuesQueryService service;
    private final CommentsService commentsService;

    @Override
    public ListDTO<CommentDTO> read(final String projectSlug, final String businessId,
            final CommentRequestParamDTO requestParams) {
        try {
            final IssueDTO issue = service.read(projectSlug, businessId);
            requestParams.setBusinessType(BusinessEntity.ISSUE.name());
            requestParams.setBusinessIdentifier(
                    createCompoundBusinessIdentifier(projectSlug, issue.getBusinessId()));
            return commentsService.read(
                    ListRequestParamMapper.apply(CommentRequestDTO.builder(), requestParams)
                            .businessType(requestParams.getBusinessType())
                            .businessIdentifier(requestParams.getBusinessIdentifier())
                            .relatedEntityBusinessType(requestParams.getRelatedEntityBusinessType())
                            .relatedEntityBusinessIdentifier(
                                    requestParams.getRelatedEntityBusinessIdentifier())
                            .build()
            );
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    private String createCompoundBusinessIdentifier(final String projectSlug,
            final String businessId) {
        return projectSlug + "#" + businessId;
    }
}
