package com.cycrilabs.vuestra.orchestrator.core.business.query.profile.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary.ProfileQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.entity.ProfilePermissionsDTO;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.security.identity.SecurityIdentity;

@RequiredArgsConstructor
@RequestScoped
public class ProfileQueryServiceImpl implements ProfileQueryService {
    private final PersonsService service;
    private final AuthenticatedUser authenticatedUser;
    private final SecurityIdentity identity;

    @Override
    public PersonDTO read() throws DataNotFoundException {
        return service.readByEmail(authenticatedUser.getEmail());
    }

    /**
     * The roles of the identity are the permissions {@code PersonEntityAugmentor} resolved for
     * this request. {@code LimitedClientPolicy} reduces them for a limited token and marks the
     * identity.
     */
    @Override
    public ProfilePermissionsDTO readPermissions() {
        return new ProfilePermissionsDTO(identity.getRoles().stream().sorted().toList(),
                identity.getAttribute(SecurityIdentityConstant.LIMITED_TO));
    }
}
