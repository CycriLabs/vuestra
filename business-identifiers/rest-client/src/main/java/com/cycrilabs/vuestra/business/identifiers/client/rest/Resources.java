package com.cycrilabs.vuestra.business.identifiers.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.business.identifiers.client.rest.definitions.boundary.BusinessIdentifierDefinitionsResource;
import com.cycrilabs.vuestra.business.identifiers.client.rest.identifiers.boundary.BusinessIdentifierGeneratorResource;

@Path("/")
public interface Resources {
    @Path("business-identifier-definitions")
    BusinessIdentifierDefinitionsResource businessIdentifierDefinitions();

    @Path("business-identifiers")
    BusinessIdentifierGeneratorResource businessIdentifiers();
}
