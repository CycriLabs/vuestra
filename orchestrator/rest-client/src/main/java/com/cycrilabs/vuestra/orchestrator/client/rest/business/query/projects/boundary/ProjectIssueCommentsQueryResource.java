package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.client.rest.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectIssueCommentsQueryResource {
    @GET
    ListDTO<CommentDTO> read(@PathParam("slug") final String projectSlug,
            @PathParam("businessId") final String businessId,
            @BeanParam @Valid final CommentRequestParamDTO listRequestParamDTO);
}
