package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectIssuesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateIssueProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteIssueProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.RankIssueProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateIssueProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.projects.api.permissions.ProjectsPermissions;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssuesCommandServiceImpl implements ProjectIssuesCommandService {
    private final ProjectAccess projectAccess;
    private final ProcessStarter processStarter;

    @RolesAllowed(ProjectsPermissions.ISSUES_CREATE)
    @Override
    public ProcessResponseDTO<IssueDTO> create(final String slug,
            final ProcessRequestDTO<CreateIssueDTO> request) {
        projectAccess.requireProject(slug, Permission.WRITE);
        final Map<String, Object> variables = Map.of(ProjectProcessConstants.PROJECT_SLUG, slug);
        return processStarter.startProcess(CreateIssueProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<String> update(final String slug,
            final String issueBid, final ProcessRequestDTO<UpdateIssueDTO> request) {
        projectAccess.requireProject(slug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, slug),
                Map.entry(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid)
        );
        return processStarter.startProcess(UpdateIssueProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<String> delete(final String slug, final String issueBid) {
        projectAccess.requireProject(slug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, slug),
                Map.entry(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid)
        );
        return processStarter.startProcess(DeleteIssueProcess.class, variables);
    }

    @Override
    public ProcessResponseDTO<Void> rank(final String slug, final String issueBid,
            final ProcessRequestDTO<RankIssueDTO> request) {
        projectAccess.requireProject(slug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, slug),
                Map.entry(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid)
        );
        return processStarter.startProcess(RankIssueProcess.class, request, variables);
    }
}
