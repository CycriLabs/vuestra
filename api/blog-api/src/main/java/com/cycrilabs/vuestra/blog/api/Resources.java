package com.cycrilabs.vuestra.blog.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsResource;

@Path("/")
public interface Resources {
    @Path("posts")
    PostsResource posts();
}
