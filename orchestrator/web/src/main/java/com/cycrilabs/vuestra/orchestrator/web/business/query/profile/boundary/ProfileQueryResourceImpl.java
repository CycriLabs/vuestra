package com.cycrilabs.vuestra.orchestrator.web.business.query.profile.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary.ProfileQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.entity.ProfilePermissionsDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.profile.boundary.ProfileQueryResource;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProfileQueryResourceImpl implements ProfileQueryResource {
    private final ProfileQueryService service;

    @Override
    public PersonDTO read() {
        try {
            return service.read();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ProfilePermissionsDTO readPermissions() {
        return service.readPermissions();
    }
}
