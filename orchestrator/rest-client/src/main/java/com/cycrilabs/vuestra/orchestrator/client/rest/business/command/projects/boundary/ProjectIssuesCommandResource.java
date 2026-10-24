package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectIssuesCommandResource {
    @POST
    ProcessResponseDTO<IssueDTO> create(@PathParam("slug") final String slug,
            @NotNull @Valid final ProcessRequestDTO<CreateIssueDTO> request);

    @POST
    @Path("{issueBid}")
    ProcessResponseDTO<String> update(@PathParam("slug") final String slug,
            @PathParam("issueBid") final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<UpdateIssueDTO> request);

    @DELETE
    @Path("{issueBid}")
    ProcessResponseDTO<String> delete(@PathParam("slug") final String slug,
            @PathParam("issueBid") final String issueBid);

    /**
     * Move an issue directly before or after another issue of the project, e.g. in the backlog.
     * Exactly one of {@code before} and {@code after} must be set to the business ID of another
     * issue of the project, otherwise the request is rejected with HTTP 400
     * {@code VALIDATION_ERROR}.
     *
     * @param slug The project slug
     * @param issueBid The business ID of the issue to move
     * @param request The issue to place the issue before or after
     * @return Ranking result
     */
    @POST
    @Path("{issueBid}/rank")
    ProcessResponseDTO<Void> rank(@PathParam("slug") final String slug,
            @PathParam("issueBid") final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<RankIssueDTO> request);
}
