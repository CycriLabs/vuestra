package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;

public interface IssuesCommandService {
    /**
     * Delete multiple issues. This operation performs a soft delete by marking issues as deleted.
     * Issues that do not exist are silently ignored. The operation returns a 204 status code on
     * success. Maximum of 1000 issues can be deleted in a single request.
     *
     * @param request The request containing the list of issue IDs to delete.
     * @return 204 No Content on success.
     */
    ProcessResponseDTO<String> bulkDelete(
            @NotNull @Valid final ProcessRequestDTO<BulkDeleteIssuesDTO> request);
}
