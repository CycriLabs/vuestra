package com.cycrilabs.vuestra.blog.client.rest.posts.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface PostsResource {
    @POST
    PostDTO create(@NotNull @Valid final CreatePostDTO post);

    @GET
    ListDTO<PostDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    @GET
    @Path("{slug}")
    PostDTO read(@PathParam("slug") final String slug);
}
