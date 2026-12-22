package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.IssueRelationshipsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.DeleteIssueRelationshipDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateIssueRelationshipProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteIssueRelationshipProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipsCommandServiceImpl implements IssueRelationshipsCommandService {
    private final ProjectAccess projectAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<IssueRelationshipDTO> create(final String projectSlug,
            final String issueBid, final ProcessRequestDTO<CreateIssueRelationshipDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, projectSlug),
                Map.entry(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid)
        );
        return processStarter.startProcess(CreateIssueRelationshipProcess.class, request,
                variables);
    }

    @Override
    public ProcessResponseDTO<String> remove(final String projectSlug, final String issueBid,
            final ProcessRequestDTO<DeleteIssueRelationshipDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, projectSlug),
                Map.entry(ProjectProcessConstants.ISSUE_BUSINESS_IDENTIFIER, issueBid)
        );
        return processStarter.startProcess(DeleteIssueRelationshipProcess.class, request,
                variables);
    }
}
