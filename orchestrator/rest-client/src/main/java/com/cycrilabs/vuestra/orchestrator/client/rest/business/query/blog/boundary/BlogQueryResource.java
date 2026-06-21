package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BlogQueryResource {
    @Path("posts")
    PostsQueryResource posts();

    @Path("posts/{slug}/comments")
    PostCommentsQueryResource postComments();
}
