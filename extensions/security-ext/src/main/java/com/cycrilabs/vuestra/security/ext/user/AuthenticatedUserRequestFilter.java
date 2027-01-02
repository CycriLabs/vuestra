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

    @Override
    public void filter(final ContainerRequestContext containerRequestContext) {
        authenticatedUserInitializer.initialize();
    }
}
