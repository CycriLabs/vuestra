package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssuesCommandResource {
    /**
     * Change the workflow state and/or assignee of multiple issues, which may belong to different
     * projects, in one process. Issues the change is invalid for are left unchanged and listed as
     * failed with the reason. Maximum of 1000 issues can be changed in a single request.
     *
     * @param request The request containing the issue IDs and the change.
     * @return The issues that were changed and the ones that failed.
     */
    @POST
    @Path("bulk-update")
    ProcessResponseDTO<BulkIssuesResultDTO> bulkUpdate(
            @NotNull @Valid final ProcessRequestDTO<BulkUpdateIssuesDTO> request);

    /**
     * Delete multiple issues in one process. This operation performs a soft delete by marking
     * issues as deleted. Issues that do not exist are listed as failed. Maximum of 1000 issues can
     * be deleted in a single request.
     *
     * @param request The request containing the list of issue IDs to delete.
     * @return The issues that were deleted and the ones that failed.
     */
    @POST
    @Path("bulk-delete")
    ProcessResponseDTO<BulkIssuesResultDTO> bulkDelete(
            @NotNull @Valid final ProcessRequestDTO<BulkDeleteIssuesDTO> request);
}
