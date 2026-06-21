package com.cycrilabs.vuestra.api.composition.api.business.command.projects.boundary;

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

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssuesCommandResource {
    /**
     * Delete multiple issues. This operation performs a soft delete by marking issues as deleted.
     * Issues that do not exist are silently ignored. The operation returns a 204 status code on
     * success. Maximum of 1000 issues can be deleted in a single request.
     *
     * @param request
     *         The request containing the list of issue IDs to delete.
     * @return 204 No Content on success.
     */
    @POST
    @Path("bulk-delete")
    ProcessResponseDTO<String> bulkDelete(
            @NotNull @Valid final ProcessRequestDTO<BulkDeleteIssuesDTO> request);
}
