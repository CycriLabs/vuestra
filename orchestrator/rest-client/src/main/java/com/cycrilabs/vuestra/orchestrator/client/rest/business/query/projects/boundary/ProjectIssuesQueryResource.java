package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectIssuesQueryResource {
    @GET
    ListDTO<IssueDTO> read(@PathParam("slug") final String slug,
            @BeanParam @Valid final IssuesRequestParamDTO requestParams);

    @GET
    @Path("{issueSlug}")
    IssueDTO read(@PathParam("slug") final String slug,
            @PathParam("issueSlug") final String issueSlug);
}
