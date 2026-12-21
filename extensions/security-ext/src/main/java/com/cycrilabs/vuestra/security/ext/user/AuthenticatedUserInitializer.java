package com.cycrilabs.vuestra.security.ext.user;

import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.security.identity.SecurityIdentity;

/**
 * Fills the request-scoped {@link AuthenticatedUser} from the token and the security identity of
 * the current request. JAX-RS requests get it through {@link AuthenticatedUserRequestFilter};
 * entry points outside JAX-RS, e.g. the MCP server, call {@link #initialize()} themselves.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class AuthenticatedUserInitializer {
    private final JsonWebToken jwt;
    private final AuthenticatedUser authenticatedUser;
    private final SecurityIdentity identity;

    /**
     * Copies the token data and, if the security identity was augmented with it, the person of
     * the user into the {@link AuthenticatedUser} of the current request.
     *
     * @return {@code true} if the person of the user is known after the call
     */
    public boolean initialize() {
        if (tokenExists()) {
            authenticatedUser.setRawToken(jwt.getRawToken());
            authenticatedUser.setEmail(jwt.getClaim(Claims.email));
            authenticatedUser.setPreferredUsername(jwt.getClaim(Claims.preferred_username));
        }
        if (identity == null || !identity.getAttributes()
                .containsKey(SecurityIdentityConstant.PERSON_ID)) {
            return false;
        }
        // In case we are within e.g. api-composition service, we may have more user info
        // available in the SecurityIdentity because of prior user augmentation.
        final Map<String, Object> attributes = identity.getAttributes();
        authenticatedUser.setPersonId(
                attributes.get(SecurityIdentityConstant.PERSON_ID).toString());
        authenticatedUser.setPersonData(identity.getAttribute(SecurityIdentityConstant.PERSON));
        return true;
    }

    private boolean tokenExists() {
        return jwt != null && jwt.getTokenID() != null;
    }
}
