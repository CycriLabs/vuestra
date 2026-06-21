package com.cycrilabs.vuestra.api.composition.api.business.query.projects.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectIssueCommentsQueryResource {
    @GET
    ListDTO<CommentDTO> read(@PathParam("slug") final String projectSlug,
            @PathParam("businessId") final String businessId,
            @BeanParam @Valid final CommentRequestParamDTO listRequestParamDTO);
}
