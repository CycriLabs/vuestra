package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.enterprise.inject.Instance;
import jakarta.interceptor.Interceptor;
import jakarta.ws.rs.ext.Provider;

import lombok.RequiredArgsConstructor;

import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestContext;
import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestFilter;

import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;

/**
 * A client request filter that adds the person ID of the authenticated user to the headers of
 * outgoing requests.
 * This propagates the identity of the user making the request to downstream services, e.g.
 * from the API Composition service to the EAM platform services.
 * The user data is coming from the {@link AuthenticatedUser} which is populated earlier via the
 * {@link PersonAugmentor}.
 */
@RequiredArgsConstructor
@Provider
@Priority(Interceptor.Priority.LIBRARY_AFTER)
public class PersonHeaderFilter implements ResteasyReactiveClientRequestFilter {
    private final Instance<AuthenticatedUser> authenticatedUser;

    @ActivateRequestContext
    @Override
    public void filter(final ResteasyReactiveClientRequestContext requestContext) {
        if (authenticatedUser.isUnsatisfied() || authenticatedUser.get().getPersonId() == null) {
            return;
        }

        requestContext.getHeaders().add(SecurityIdentityConstant.HEADER_PERSON_ID,
                authenticatedUser.get().getPersonId());
    }
}
