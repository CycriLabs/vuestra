package com.cycrilabs.vuestra.comments.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsResource;

@Path("/")
public interface Resources {
    @Path("comments")
    CommentsResource comments();
}
