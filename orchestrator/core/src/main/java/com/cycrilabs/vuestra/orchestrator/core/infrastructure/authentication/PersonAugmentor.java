package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.smallrye.mutiny.Uni;

/**
 * Augments the SecurityIdentity with Person entity information. Each time an authenticated
 * request is made, this augmentor fetches the Person entity associated with the authenticated
 * user's email and adds relevant attributes to the SecurityIdentity.
 * This is mainly necessary for propagating the original user identity into the BPM engine. When
 * a process is started, the BPM engine needs to know which Person initiated the process to pass
 * it as the process starter, see
 * {@link
 * com.cycrilabs.eam.bpm.api.processes.control.ProcessVariableCreator.ProcessVariableBuilder#withGeneralVariables}.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class PersonAugmentor implements SecurityIdentityAugmentor {
    private final PersonEntityAugmentor personEntityAugmentor;

    @Override
    public Uni<SecurityIdentity> augment(final SecurityIdentity identity,
            final AuthenticationRequestContext context) {
        if (identity.isAnonymous()) {
            return Uni.createFrom().item(identity);
        }

        return context.runBlocking(() -> personEntityAugmentor.augment(identity));
    }
}
