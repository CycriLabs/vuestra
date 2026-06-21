package com.cycrilabs.vuestra.business.identifiers.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.client.rest.Resources;
import com.cycrilabs.vuestra.business.identifiers.client.rest.definitions.boundary.BusinessIdentifierDefinitionsResource;
import com.cycrilabs.vuestra.business.identifiers.client.rest.identifiers.boundary.BusinessIdentifierGeneratorResource;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifiersResourceImpl implements Resources {
    private final BusinessIdentifierDefinitionsResource identifierDefinitionsResource;
    private final BusinessIdentifierGeneratorResource identifierGeneratorResource;

    @Override
    public BusinessIdentifierDefinitionsResource businessIdentifierDefinitions() {
        return identifierDefinitionsResource;
    }

    @Override
    public BusinessIdentifierGeneratorResource businessIdentifiers() {
        return identifierGeneratorResource;
    }
}
