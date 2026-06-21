package com.cycrilabs.vuestra.api.composition.api.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.api.composition.api.business.command.projects.entity.DeleteIssueRelationshipDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssueRelationshipsCommandResource {
    /**
     * Create a new relationship between the source issue and a target issue
     *
     * @param projectSlug
     *         The project slug
     * @param issueBid
     *         The source issue business ID
     * @param request
     *         The relationship to create
     * @return The created relationship
     */
    @POST
    @Path("create")
    ProcessResponseDTO<IssueRelationshipDTO> create(
            @PathParam("slug") final String projectSlug,
            @PathParam("businessId") final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<CreateIssueRelationshipDTO> request);

    /**
     * Delete a relationship
     *
     * @param projectSlug
     *         The project slug
     * @param issueBid
     *         The source issue business ID
     * @return Deletion result
     */
    @POST
    @Path("remove")
    ProcessResponseDTO<String> remove(
            @PathParam("slug") final String projectSlug,
            @PathParam("businessId") final String issueBid,
            @NotNull @Valid final ProcessRequestDTO<DeleteIssueRelationshipDTO> request);
}
