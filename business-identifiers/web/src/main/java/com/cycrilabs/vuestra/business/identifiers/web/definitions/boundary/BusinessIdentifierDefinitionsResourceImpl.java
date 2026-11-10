package com.cycrilabs.vuestra.business.identifiers.web.definitions.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.BusinessIdentifierDefinitionsService;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.InvalidIdentifierPatternException;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.BusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.client.rest.definitions.boundary.BusinessIdentifierDefinitionsResource;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

import io.quarkus.security.Authenticated;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifierDefinitionsResourceImpl
        implements BusinessIdentifierDefinitionsResource {
    private final BusinessIdentifierDefinitionsService service;

    @Authenticated
    @Override
    public BusinessIdentifierDefinitionDTO create(
            final CreateBusinessIdentifierDefinitionDTO payload,
            final ExecutionParamDTO executionParams
    ) {
        try {
            return service.create(payload);
        } catch (final DuplicateEntityKeyException | InvalidIdentifierPatternException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public BusinessIdentifierDefinitionDTO read(final String patternId) {
        try {
            return service.read(patternId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public Response delete(final String patternId) {
        try {
            service.delete(patternId);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }
}
