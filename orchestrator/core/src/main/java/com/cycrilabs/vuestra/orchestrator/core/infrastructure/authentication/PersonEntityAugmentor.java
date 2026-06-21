package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

import io.quarkus.logging.Log;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;

@RequiredArgsConstructor
@ApplicationScoped
class PersonEntityAugmentor {
    private final PersonsService personsService;

    @ActivateRequestContext
    public SecurityIdentity augment(final SecurityIdentity identity) {
        final QuarkusSecurityIdentity.Builder builder = QuarkusSecurityIdentity.builder(identity);
        final String email = identity.getPrincipal().getName();

        try {
            final PersonDTO entity = personsService.readByEmail(email);
            builder.addAttribute(SecurityIdentityConstant.PERSON_ID, entity.getId());
            builder.addAttribute(SecurityIdentityConstant.PERSON, JsonUtil.toMap(entity));
        } catch (final Exception e) {
            Log.infof("No connected user found for mail %s.", email);
        }

        return builder.build();
    }
}
