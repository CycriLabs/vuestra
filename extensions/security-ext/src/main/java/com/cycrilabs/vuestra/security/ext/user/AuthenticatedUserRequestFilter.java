package com.cycrilabs.vuestra.security.ext.user;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.ext.Provider;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION)
public class AuthenticatedUserRequestFilter implements ContainerRequestFilter {
    private final AuthenticatedUserInitializer authenticatedUserInitializer;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public void filter(final ContainerRequestContext containerRequestContext) {
        if (!authenticatedUserInitializer.initialize() && containerRequestContext.getHeaders()
                .containsKey(SecurityIdentityConstant.HEADER_PERSON_ID)) {
            // usually available in incoming requests from api-gateway to platform backing modules
            // when user augmentation is not in place
            // this is set in the api-composition for each outgoing request
            authenticatedUser.setPersonId(containerRequestContext.getHeaders()
                    .get(SecurityIdentityConstant.HEADER_PERSON_ID).getFirst());
        }
    }
}
