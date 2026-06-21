package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.IssueRelationshipsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.DeleteIssueRelationshipDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.IssueRelationshipsCommandResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipsCommandResourceImpl implements IssueRelationshipsCommandResource {
    private final IssueRelationshipsCommandService service;

    @Override
    public ProcessResponseDTO<IssueRelationshipDTO> create(final String projectSlug,
            final String issueBid, final ProcessRequestDTO<CreateIssueRelationshipDTO> request) {
        return service.create(projectSlug, issueBid, request);
    }

    @Override
    public ProcessResponseDTO<String> remove(final String projectSlug, final String issueBid,
            final ProcessRequestDTO<DeleteIssueRelationshipDTO> request) {
        return service.remove(projectSlug, issueBid, request);
    }
}
