package com.cycrilabs.vuestra.comments.client.rest.comments.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.UpdateCommentDTO;
import com.cycrilabs.vuestra.comments.client.rest.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.validation.groups.ValidationGroups;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CommentsResource {
    @POST
    CommentDTO create(@NotNull @Valid @ConvertGroup(to = ValidationGroups.All.class)
    final CreateCommentDTO comment);

    @GET
    @Path("{id}")
    CommentDTO read(@PathParam("id") @NotNull final UUID id);

    @GET
    ListDTO<CommentDTO> read(@BeanParam @Valid final CommentRequestParamDTO commentRequestParam);

    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") final UUID id, @NotNull @Valid final UpdateCommentDTO comment);

    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);
}
