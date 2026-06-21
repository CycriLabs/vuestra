package com.cycrilabs.vuestra.attachments.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.attachments.client.rest.attachments.boundary.AttachmentsResource;

@Path("/")
public interface Resources {
    @Path("attachments")
    AttachmentsResource attachments();
}
