package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectIssueCommentsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateIssueCommentProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueCommentsCommandServiceImpl
        implements ProjectIssueCommentsCommandService {
    private final ProjectAccess projectAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<CommentDTO> create(final String slug, final String issueBid,
            final ProcessRequestDTO<CreateCommentDTO> request) {
        projectAccess.requireProject(slug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, slug),
                Map.entry(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid)
        );
        return processStarter.startProcess(CreateIssueCommentProcess.class, request, variables);
    }
}
