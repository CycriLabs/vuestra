package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssueRelationshipsQueryResource {
    /**
     * Get all relationships for an issue
     *
     * @param projectSlug The project slug
     * @param businessId The issue business ID
     * @return List of relationships
     */
    @GET
    ListDTO<IssueRelationshipDTO> read(@PathParam("slug") final String projectSlug,
            @PathParam("businessId") final String businessId);
}
