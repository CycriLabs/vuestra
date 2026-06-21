package com.cycrilabs.vuestra.attachments.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsResource;

@Path("/")
public interface Resources {
    @Path("attachments")
    AttachmentsResource attachments();
}
