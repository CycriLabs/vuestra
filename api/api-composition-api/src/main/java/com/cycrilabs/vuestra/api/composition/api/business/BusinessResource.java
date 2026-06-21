package com.cycrilabs.vuestra.api.composition.api.business;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.api.composition.api.business.command.CommandResource;
import com.cycrilabs.vuestra.api.composition.api.business.query.QueryResource;

public interface BusinessResource {
    @Path("query")
    QueryResource query();

    @Path("command")
    CommandResource command();
}
