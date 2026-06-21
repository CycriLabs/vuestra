package com.cycrilabs.vuestra.api.composition.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.api.composition.api.business.BusinessResource;

@Path("/")
public interface Resources {
    @Path("business")
    BusinessResource business();
}
