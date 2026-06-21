package com.cycrilabs.vuestra.orchestrator.core.business.query.profile.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary.ProfileQueryService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProfileQueryServiceImpl implements ProfileQueryService {
    private final PersonsService service;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public PersonDTO read() throws DataNotFoundException {
        return service.readByEmail(authenticatedUser.getEmail());
    }
}
