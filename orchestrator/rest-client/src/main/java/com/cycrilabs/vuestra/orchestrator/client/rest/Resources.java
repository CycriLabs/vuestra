package com.cycrilabs.vuestra.orchestrator.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.BusinessResource;

@Path("/")
public interface Resources {
    @Path("business")
    BusinessResource business();
}
