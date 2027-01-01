package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.Permission;
import java.security.Principal;
import java.util.Map;
import java.util.Set;

import jakarta.json.Json;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;

import io.quarkus.security.StringPermission;
import io.quarkus.security.credential.TokenCredential;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.HttpSecurityPolicy.CheckResult;

class LimitedClientPolicyTest {
    private static final String ID = "0197d0f0-5b1c-7c1e-9d53-0a4f3f0c1b2a";
    private static final String SESSIONS = "/business/command/agent-sessions";
    private static final String PERMISSIONS = "/business/query/profile/me/permissions";
    private static final Permission SCOPE = new StringPermission("email");

    private static SecurityIdentity identity(final Object azp, final String... roles) {
        return QuarkusSecurityIdentity.builder()
                .setPrincipal(new Token(azp == null ? Map.of() : Map.of("azp", azp)))
                .addCredential(new TokenCredential("token", "bearer"))
                .addAttribute(SecurityIdentityConstant.PERSON_ID, ID)
                .addPermission(SCOPE)
                .addRoles(Set.of(roles))
                .build();
    }

    private static CheckResult upload(final String method, final String path) {
        return LimitedClientPolicy.check(identity("vuestra-cli"), method, path);
    }

    @ParameterizedTest
    @CsvSource({
            "POST, " + SESSIONS,
            "PUT, " + SESSIONS + "/" + ID + "/files",
            "PUT, " + SESSIONS + "/0197D0F0-5B1C-7C1E-9D53-0A4F3F0C1B2A/files",
            "GET, " + PERMISSIONS
    })
    void permitsTheRequestsOfTheClient(final String method, final String path) {
        assertThat(upload(method, path).isPermitted()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "GET, " + SESSIONS,
            "PUT, " + SESSIONS,
            "post, " + SESSIONS,
            "OPTIONS, " + SESSIONS,
            "DELETE, " + SESSIONS + "/" + ID,
            "POST, " + SESSIONS + "/" + ID + "/files",
            "PUT, " + SESSIONS + "/" + ID + "/access",
            "HEAD, " + PERMISSIONS,
            "GET, /business/query/profile/me",
            "GET, /business/query/agent-sessions",
            "POST, /mcp",
            "GET, /public/accounting/securities/" + ID + "/icon",
            "GET, /does-not-exist",
            "GET, /"
    })
    void refusesOtherRequests(final String method, final String path) {
        assertThat(upload(method, path).isPermitted()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            SESSIONS + "/",
            "/" + SESSIONS,
            "/business//command/agent-sessions",
            "/business/command/./agent-sessions",
            "/business/query/../command/agent-sessions",
            "/business/command/agent%2Dsessions",
            "/business/command%2Fagent-sessions",
            "/business;a=b/command/agent-sessions",
            SESSIONS + ";a=b",
            SESSIONS + "\n",
            SESSIONS + "?a=b",
            "/Business/command/agent-sessions",
            "business/command/agent-sessions",
            ""
    })
    void refusesOtherSpellingsOfAnAllowedPath(final String path) {
        assertThat(upload("POST", path).isPermitted()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "1-1-1-1-1", "a", "..", "", ID + "/" + ID, ID + ";a=b", ID + "%20" })
    void refusesIdsThatAreNoUuid(final String id) {
        assertThat(upload("PUT", SESSIONS + "/" + id + "/files").isPermitted()).isFalse();
    }

    @Test
    void refusesARequestWithoutPath() {
        assertThat(upload("GET", null).isPermitted()).isFalse();
    }

    @Test
    void keepsOnlyThePermissionsOfTheClient() {
        final SecurityIdentity identity =
                identity("vuestra-cli", "agent-sessions.create", "projects.create");

        final SecurityIdentity limited =
                LimitedClientPolicy.check(identity, "GET", PERMISSIONS).getAugmentedIdentity();

        assertThat(limited.getRoles()).containsExactly("agent-sessions.create");
        assertThat(limited.checkPermissionBlocking(SCOPE)).isFalse();
        assertThat(limited.getPrincipal()).isSameAs(identity.getPrincipal());
        assertThat(limited.getCredentials()).isEqualTo(identity.getCredentials());
        assertThat(limited.<String>getAttribute(SecurityIdentityConstant.PERSON_ID)).isEqualTo(ID);
    }

    @Test
    void addsNoPermissionThePersonDoesNotHave() {
        final SecurityIdentity limited = LimitedClientPolicy.check(
                identity("vuestra-cli", "projects.create"), "GET", PERMISSIONS)
                .getAugmentedIdentity();

        assertThat(limited.getRoles()).isEmpty();
    }

    @Test
    void marksTheIdentityAlsoWithoutPerson() {
        final SecurityIdentity withoutPerson = QuarkusSecurityIdentity.builder()
                .setPrincipal(new Token(Map.of("azp", "vuestra-cli"))).build();

        final SecurityIdentity limited =
                LimitedClientPolicy.check(withoutPerson, "GET", PERMISSIONS)
                        .getAugmentedIdentity();

        assertThat(limited.<String>getAttribute(SecurityIdentityConstant.LIMITED_TO))
                .isEqualTo("agent-session-upload");
    }

    @Test
    void readsTheClientAlsoFromAJsonValue() {
        assertThat(LimitedClientPolicy.check(identity(Json.createValue("vuestra-cli")), "GET",
                "/mcp").isPermitted()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "vuestra-ui", "vuestra-mcp", "vuestra", "VUESTRA-CLI" })
    void leavesTokensOfOtherClientsAsTheyAre(final String clientId) {
        final CheckResult result = LimitedClientPolicy.check(
                identity(clientId, "projects.create"), "POST", "/mcp");

        assertThat(result.isPermitted()).isTrue();
        assertThat(result.getAugmentedIdentity()).isNull();
    }

    @Test
    void leavesRequestsWithoutTokenToTheEndpoints() {
        final Principal anonymous = () -> "";

        final CheckResult result = LimitedClientPolicy.check(
                QuarkusSecurityIdentity.builder().setPrincipal(anonymous).setAnonymous(true)
                        .build(), "GET", "/public/calendar/feeds");

        assertThat(result.isPermitted()).isTrue();
        assertThat(result.getAugmentedIdentity()).isNull();
    }

    private record Token(Map<String, Object> claims) implements JsonWebToken {
        @Override
        public String getName() {
            return "alice";
        }

        @Override
        public Set<String> getClaimNames() {
            return claims.keySet();
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T getClaim(final String claimName) {
            return (T) claims.get(claimName);
        }
    }
}
