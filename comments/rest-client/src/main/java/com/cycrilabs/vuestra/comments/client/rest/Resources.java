package com.cycrilabs.vuestra.comments.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.comments.client.rest.comments.boundary.CommentsResource;

@Path("/")
public interface Resources {
    @Path("comments")
    CommentsResource comments();
}
