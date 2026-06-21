package com.cycrilabs.vuestra.business.identifiers.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.BusinessIdentifierDefinitionsResource;
import com.cycrilabs.vuestra.business.identifiers.api.identifiers.boundary.BusinessIdentifierGeneratorResource;

@Path("/")
public interface Resources {
    @Path("business-identifier-definitions")
    BusinessIdentifierDefinitionsResource businessIdentifierDefinitions();

    @Path("business-identifiers")
    BusinessIdentifierGeneratorResource businessIdentifiers();
}
