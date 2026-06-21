package com.cycrilabs.vuestra.blog.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.blog.client.rest.posts.boundary.PostsResource;

@Path("/")
public interface Resources {
    @Path("posts")
    PostsResource posts();
}
