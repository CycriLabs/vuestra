package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BlogCommandResource {
    @Path("posts")
    PostsCommandResource posts();

    @Path("posts/{slug}/comments")
    PostCommentsCommandResource postComments();
}
