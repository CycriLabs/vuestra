package com.cycrilabs.vuestra.business.identifiers.web.identifiers.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.api.identifiers.boundary.BusinessIdentifiersService;
import com.cycrilabs.vuestra.business.identifiers.client.rest.identifiers.boundary.BusinessIdentifierGeneratorResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifierGeneratorResourceImpl
        implements BusinessIdentifierGeneratorResource {
    private final BusinessIdentifiersService service;

    @Override
    public String create(final String patternId) {
        try {
            return service.create(patternId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public String read(final String patternId) {
        try {
            return service.read(patternId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }
}
