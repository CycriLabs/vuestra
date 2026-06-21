package com.cycrilabs.vuestra.projects.api.issues.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssueRelationshipsResource {
    /**
     * Create a new relationship between the source issue and a target issue
     *
     * @param projectSlug
     *         The project slug
     * @param businessId
     *         The source issue business ID
     * @param relationship
     *         The relationship to create
     * @return The created relationship
     */
    @POST
    IssueRelationshipDTO create(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId,
            @NotNull @Valid final CreateIssueRelationshipDTO relationship);

    /**
     * Get all relationships for an issue
     *
     * @param projectSlug
     *         The project slug
     * @param businessId
     *         The issue business ID
     * @return List of relationships
     */
    @GET
    ListDTO<IssueRelationshipDTO> read(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId);

    /**
     * Delete a relationship
     *
     * @param projectSlug
     *         The project slug
     * @param businessId
     *         The source issue business ID
     * @param relationshipId
     *         The relationship ID to delete
     * @return 204 No Content on success
     */
    @DELETE
    @Path("{relationshipId}")
    Response delete(@PathParam("projectSlug") final String projectSlug,
            @PathParam("businessId") final String businessId,
            @PathParam("relationshipId") final UUID relationshipId);
}
