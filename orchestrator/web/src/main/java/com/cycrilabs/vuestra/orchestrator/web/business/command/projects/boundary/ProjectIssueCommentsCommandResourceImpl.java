package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectIssueCommentsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectIssueCommentsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueCommentsCommandResourceImpl
        implements ProjectIssueCommentsCommandResource {
    private final ProjectIssueCommentsCommandService service;

    @Override
    public ProcessResponseDTO<CommentDTO> create(final String slug, final String issueBid,
            final ProcessRequestDTO<CreateCommentDTO> request) {
        return service.create(slug, issueBid, request);
    }
}
