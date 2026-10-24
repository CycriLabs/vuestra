package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectIssuesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectIssuesCommandResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssuesCommandResourceImpl implements ProjectIssuesCommandResource {
    private final ProjectIssuesCommandService service;

    @Override
    public ProcessResponseDTO<IssueDTO> create(final String slug,
            final ProcessRequestDTO<CreateIssueDTO> request) {
        return service.create(slug, request);
    }

    @Override
    public ProcessResponseDTO<String> update(final String slug,
            final String issueBid, final ProcessRequestDTO<UpdateIssueDTO> request) {
        return service.update(slug, issueBid, request);
    }

    @Override
    public ProcessResponseDTO<String> delete(final String slug, final String issueBid) {
        return service.delete(slug, issueBid);
    }

    @Override
    public ProcessResponseDTO<Void> rank(final String slug, final String issueBid,
            final ProcessRequestDTO<RankIssueDTO> request) {
        return service.rank(slug, issueBid, request);
    }
}
