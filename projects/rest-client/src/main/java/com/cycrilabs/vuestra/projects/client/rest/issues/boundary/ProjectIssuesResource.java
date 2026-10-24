package com.cycrilabs.vuestra.projects.client.rest.issues.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.validation.groups.ValidationGroups;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectIssuesResource {
    @POST
    IssueDTO create(@PathParam("projectSlug") final String projectSlug,
            @NotNull @Valid @ConvertGroup(to = ValidationGroups.All.class)
            final CreateIssueDTO issue);

    @GET
    ListDTO<IssueDTO> read(@PathParam("projectSlug") final String projectSlug,
            @BeanParam @Valid final IssuesRequestParamDTO requestParams);

    @GET
    @Path("{businessId}")
    IssueDTO read(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId);

    @GET
    @Path("{businessId}/children")
    ListDTO<IssueDTO> readChildren(@PathParam("projectSlug") @NotNull final String projectSlug,
            @PathParam("businessId") @NotNull final String businessId,
            @BeanParam @NotNull final ListRequestParamDTO requestParams);

    @GET
    @Path("{businessId}/parent")
    IssueDTO readParent(@PathParam("projectSlug") @NotNull final String projectSlug,
            @PathParam("businessId") @NotNull final String businessId);

    @PUT
    @Path("{businessId}")
    Response update(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId,
            @NotNull @Valid final UpdateIssueDTO issue);

    /**
     * Move an issue directly before or after another issue of the project, e.g. in the backlog,
     * by changing its rank only. Exactly one of {@code before} and {@code after} must be set to
     * the business ID of another issue of the project, otherwise the request is rejected with
     * HTTP 400. Lists sorted by {@code rank} show the new order.
     *
     * @param projectSlug The project business id.
     * @param businessId The issue business id.
     * @param payload The issue to place the issue before or after.
     * @return 204 if the issue was moved, 404 if the issue does not exist.
     */
    @POST
    @Path("{businessId}/rank")
    Response rank(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId,
            @NotNull @Valid final RankIssueDTO payload);

    /**
     * Delete an issue. This operation is idempotent. If the issue exists, the operations deletes
     * the issue and returns a 204 status code. If the issue does not exist, the operation returns
     * a 404 status code.
     *
     * @param projectSlug The project business id.
     * @param businessId The issue business id.
     * @return 204 if the issue was deleted, 404 if the issue does not exist.
     */
    @DELETE
    @Path("{businessId}")
    Response delete(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId);
}
