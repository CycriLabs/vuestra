package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;

public interface ProjectIssuesCommandService {
    ProcessResponseDTO<IssueDTO> create(final String slug,
            @NotNull @Valid final ProcessRequestDTO<CreateIssueDTO> request);

    ProcessResponseDTO<String> update(final String slug, final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<UpdateIssueDTO> request);

    ProcessResponseDTO<String> delete(final String slug, final String issueBid);

    ProcessResponseDTO<Void> rank(final String slug, final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<RankIssueDTO> request);
}
