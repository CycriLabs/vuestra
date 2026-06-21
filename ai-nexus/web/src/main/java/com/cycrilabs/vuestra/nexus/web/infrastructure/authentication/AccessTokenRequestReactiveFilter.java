package com.cycrilabs.vuestra.nexus.web.infrastructure.authentication;

import jakarta.annotation.Priority;
import jakarta.ws.rs.ext.Provider;

import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestContext;

import io.quarkus.oidc.client.reactive.filter.OidcClientRequestReactiveFilter;

@Provider
@Priority(1000)
public class AccessTokenRequestReactiveFilter extends OidcClientRequestReactiveFilter {
    // This class is intentionally empty. It is to ensure that the OIDC client filter is registered
    // for all REST clients. However, keep in mind that this also adds the OIDC token to any calls
    // unrelated to authentication or the EAM platform.
    // Therefore, we need to not add the token in certain cases.
    private static final String[] EXCLUDED_HOSTS = {
            "googleapis.com",
            "api.groq.com"
    };

    @Override
    public void filter(final ResteasyReactiveClientRequestContext requestContext) {
        if (requestContext.getUri().getAuthority() != null) {
            for (final String excludedHost : EXCLUDED_HOSTS) {
                if (requestContext.getUri().getAuthority().contains(excludedHost)) {
                    // Skip adding the token for excluded hosts
                    return;
                }
            }
        }
        super.filter(requestContext);
    }
}
