package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.DeleteIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;

public interface IssueRelationshipsCommandService {
    /**
     * Create a new relationship between the source issue and a target issue
     *
     * @param projectSlug The project slug
     * @param issueBid The source issue business ID
     * @param request The relationship to create
     * @return The created relationship
     */
    ProcessResponseDTO<IssueRelationshipDTO> create(
            final String projectSlug,
            final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<CreateIssueRelationshipDTO> request);

    /**
     * Delete a relationship
     *
     * @param projectSlug The project slug
     * @param issueBid The source issue business ID
     * @return Deletion result
     */
    ProcessResponseDTO<String> remove(
            final String projectSlug,
            final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<DeleteIssueRelationshipDTO> request);
}
