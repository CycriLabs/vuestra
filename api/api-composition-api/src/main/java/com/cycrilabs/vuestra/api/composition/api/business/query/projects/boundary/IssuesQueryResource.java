package com.cycrilabs.vuestra.api.composition.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IssuesQueryResource {
    @GET
    ListDTO<IssueDTO> read(@BeanParam @Valid final IssuesRequestParamDTO requestParams);

    @GET
    @Path("{id}")
    IssueDTO read(@PathParam("id") final UUID id);

    /**
     * Get all child issues for a given parent issue.
     *
     * @param id
     *         The parent issue ID.
     * @param requestParams
     *         The pagination and sorting parameters.
     * @return Paginated list of child issues.
     */
    @GET
    @Path("{id}/children")
    ListDTO<IssueDTO> readChildren(@PathParam("id") final UUID id,
            @BeanParam @Valid final ListRequestParamDTO requestParams);
}
