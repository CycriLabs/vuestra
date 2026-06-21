package com.cycrilabs.vuestra.security.ext.user;

import java.util.Map;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.ext.Provider;

import lombok.RequiredArgsConstructor;

import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.security.identity.SecurityIdentity;

@RequiredArgsConstructor
@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION)
public class AuthenticatedUserRequestFilter implements ContainerRequestFilter {
    private final JsonWebToken jwt;
    private final AuthenticatedUser authenticatedUser;
    private final SecurityIdentity identity;

    @Override
    public void filter(final ContainerRequestContext containerRequestContext) {
        if (tokenExists()) {
            enrichAuthenticatedUser();
        }

        if (identity != null && identity.getAttributes()
                .containsKey(SecurityIdentityConstant.PERSON_ID)) {
            // In case we are within e.g. api-composition service, we may have more user info
            // available in the SecurityIdentity because of prior user augmentation.
            final Map<String, Object> attributes = identity.getAttributes();
            authenticatedUser.setPersonId(
                    attributes.get(SecurityIdentityConstant.PERSON_ID).toString());
            authenticatedUser.setPersonData(identity.getAttribute(SecurityIdentityConstant.PERSON));
        } else if (containerRequestContext.getHeaders()
                .containsKey(SecurityIdentityConstant.HEADER_PERSON_ID)) {
            // usually available in incoming requests from api-gateway to platform backing modules
            // when user augmentation is not in place
            // this is set in the api-composition for each outgoing request
            authenticatedUser.setPersonId(containerRequestContext.getHeaders()
                    .get(SecurityIdentityConstant.HEADER_PERSON_ID).getFirst());
        }
    }

    private boolean tokenExists() {
        return jwt != null && jwt.getTokenID() != null;
    }

    private void enrichAuthenticatedUser() {
        authenticatedUser.setRawToken(jwt.getRawToken());
        authenticatedUser.setEmail(jwt.getClaim(Claims.email));
        authenticatedUser.setPreferredUsername(jwt.getClaim(Claims.preferred_username));
    }
}
