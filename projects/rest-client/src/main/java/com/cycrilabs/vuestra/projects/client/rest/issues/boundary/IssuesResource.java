package com.cycrilabs.vuestra.projects.client.rest.issues.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssuesResource {
    /**
     * Get a paginated list of issues based on the provided filtering, sorting, and pagination
     * parameters.
     *
     * @param requestParams The request parameters for listing issues.
     * @return A paginated list of issue DTOs.
     */
    @GET
    ListDTO<IssueDTO> read(@BeanParam @Valid final IssuesRequestParamDTO requestParams);

    /**
     * Get a specific issue by its internal UUID. It returns a 400 status code if the issue is
     * not found.
     *
     * @param id the internal UUID of the issue
     * @return the issue DTO
     */
    @GET
    @Path("{id}")
    IssueDTO read(@PathParam("id") final UUID id);

    /**
     * Change the workflow state and/or assignee of multiple issues, which may belong to different
     * projects. Issues the change is invalid for are left unchanged and listed as failed with the
     * reason. Maximum of 1000 issues can be changed in a single request.
     *
     * @param bulkUpdateRequest The request containing the issue IDs and the change.
     * @return The issues that were changed and the ones that failed.
     */
    @POST
    @Path("bulk-update")
    BulkIssuesResultDTO bulkUpdate(@NotNull @Valid final BulkUpdateIssuesDTO bulkUpdateRequest);

    /**
     * Delete multiple issues. This operation performs a soft delete by marking issues as deleted.
     * Issues that do not exist are listed as failed. Maximum of 1000 issues can be deleted in a
     * single request.
     *
     * @param bulkDeleteRequest The request containing the list of issue IDs to delete.
     * @return The issues that were deleted and the ones that failed.
     */
    @POST
    @Path("bulk-delete")
    BulkIssuesResultDTO bulkDelete(@NotNull @Valid final BulkDeleteIssuesDTO bulkDeleteRequest);

    /**
     * Get all child issues for a given parent issue.
     *
     * @param id The parent issue ID.
     * @param requestParams The pagination and sorting parameters.
     * @return Paginated list of child issues.
     */
    @GET
    @Path("{id}/children")
    ListDTO<IssueDTO> readChildren(@PathParam("id") final UUID id,
            @BeanParam @Valid final ListRequestParamDTO requestParams);
}
