package com.cycrilabs.vuestra.orchestrator.client.rest.business;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.CommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.QueryResource;

public interface BusinessResource {
    @Path("query")
    QueryResource query();

    @Path("command")
    CommandResource command();
}
