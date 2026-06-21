package com.cycrilabs.vuestra.api.composition.api.business.query.comments.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CommentsQueryResource {
    @GET
    @Path("{id}")
    CommentDTO read(@PathParam("id") final @NotNull UUID id);

    @GET
    ListDTO<CommentDTO> read(@BeanParam @Valid final CommentRequestParamDTO listRequestParam);
}
