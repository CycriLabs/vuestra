package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.agentsessions.api.permissions.AgentSessionsPermissions;

/**
 * The Keycloak clients whose tokens are meant for one purpose only. Their tokens can send the
 * listed requests, everything else is refused, also endpoints that are added later. They are
 * deliberately part of the code and not of the configuration.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum LimitedClient {
    /**
     * Local tools that store AI sessions with their files.
     */
    AGENT_SESSION_UPLOAD("vuestra-cli", "agent-session-upload",
            Set.of(AgentSessionsPermissions.AGENT_SESSIONS_CREATE),
            List.of(new AllowedRequest("POST", "/business/command/agent-sessions"),
                    new AllowedRequest("PUT", "/business/command/agent-sessions/{id}/files"),
                    new AllowedRequest("GET", "/business/query/profile/me/permissions")));

    /**
     * The name of the client in Keycloak, in the claim {@code azp} of its tokens.
     */
    private final String clientId;
    /**
     * What the tokens are limited to, as told to clients in the field {@code limitedTo}.
     */
    private final String limitedTo;
    /**
     * The permissions a token keeps, as far as the person has them.
     */
    private final Set<String> permissions;
    @Getter(AccessLevel.NONE)
    private final List<AllowedRequest> allowedRequests;

    static Optional<LimitedClient> ofClientId(final String clientId) {
        for (final LimitedClient client : values()) {
            if (client.clientId.equals(clientId)) {
                return Optional.of(client);
            }
        }
        return Optional.empty();
    }

    /**
     * Whether tokens of this client can send a request.
     *
     * @param path the path as the client sent it, without the query. It is not decoded or
     *         normalized, so another spelling of an allowed path is refused.
     */
    public boolean allows(final String method, final String path) {
        return path != null && allowedRequests.stream()
                .anyMatch(request -> request.matches(method, path));
    }

    private record AllowedRequest(String method, Pattern path) {
        private static final String ID = "{id}";
        private static final String UUID_PATTERN =
                "[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";

        /**
         * @param template the exact path, in which {@code {id}} stands for a UUID
         */
        private AllowedRequest(final String method, final String template) {
            this(method, Pattern.compile(
                    Pattern.quote(template).replace(ID, "\\E" + UUID_PATTERN + "\\Q")));
        }

        private boolean matches(final String requestMethod, final String requestPath) {
            return method.equals(requestMethod) && path.matcher(requestPath).matches();
        }
    }
}
