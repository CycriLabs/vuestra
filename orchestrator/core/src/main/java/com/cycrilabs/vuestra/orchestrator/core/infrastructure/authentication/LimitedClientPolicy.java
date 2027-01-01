package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.JsonString;

import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;

import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.HttpSecurityPolicy;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;

/**
 * Limits the tokens of every {@link LimitedClient} to its requests and permissions. It has no
 * {@link #name()}, so Quarkus calls it for every request before any endpoint, also for those
 * outside JAX-RS such as the MCP server. It runs after {@link PersonAugmentor}, and also limits
 * an identity without person.
 */
@ApplicationScoped
public class LimitedClientPolicy implements HttpSecurityPolicy {
    @Override
    public Uni<CheckResult> checkPermission(final RoutingContext request,
            final Uni<SecurityIdentity> identity,
            final AuthorizationRequestContext requestContext) {
        return identity.map(
                user -> check(user, request.request().method().name(), request.request().path()));
    }

    static CheckResult check(final SecurityIdentity identity, final String method,
            final String path) {
        final Optional<LimitedClient> client = LimitedClient.ofClientId(clientId(identity));
        if (client.isEmpty()) {
            return CheckResult.PERMIT;
        }
        return client.get().allows(method, path)
               ? new CheckResult(true, limit(identity, client.get()))
               : CheckResult.DENY;
    }

    /**
     * The identity with only the permissions of the client, marked as limited. It is not copied
     * with {@code QuarkusSecurityIdentity.builder(identity)}, which would keep all permissions.
     */
    private static SecurityIdentity limit(final SecurityIdentity identity,
            final LimitedClient client) {
        final Set<String> permissions = identity.getRoles().stream()
                .filter(client.getPermissions()::contains)
                .collect(Collectors.toSet());
        return QuarkusSecurityIdentity.builder()
                .setPrincipal(identity.getPrincipal())
                .addCredentials(identity.getCredentials())
                .addAttributes(identity.getAttributes())
                .addAttribute(SecurityIdentityConstant.LIMITED_TO, client.getLimitedTo())
                .addRoles(permissions)
                .build();
    }

    private static String clientId(final SecurityIdentity identity) {
        if (!(identity.getPrincipal() instanceof final JsonWebToken token)) {
            return null;
        }
        final Object value = token.getClaim(Claims.azp.name());
        return value instanceof final JsonString string ? string.getString() : (String) value;
    }
}
