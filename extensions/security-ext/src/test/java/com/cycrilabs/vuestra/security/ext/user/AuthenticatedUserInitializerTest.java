package com.cycrilabs.vuestra.security.ext.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;

import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusPrincipal;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;

class AuthenticatedUserInitializerTest {
    private static final String PERSON_ID = "00000000-0000-0000-0000-000000000001";

    private final AuthenticatedUser user = new AuthenticatedUser();

    private static SecurityIdentity identity(final Map<String, Object> attributes) {
        return QuarkusSecurityIdentity.builder()
                .setPrincipal(new QuarkusPrincipal("amy"))
                .addAttributes(attributes)
                .build();
    }

    private static JsonWebToken token(final Map<String, Object> claims) {
        return new JsonWebToken() {
            @Override
            public String getName() {
                return "amy";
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
        };
    }

    private boolean initialize(final Map<String, Object> claims,
            final Map<String, Object> attributes) {
        return new AuthenticatedUserInitializer(token(claims), user, identity(attributes))
                .initialize();
    }

    @Test
    void takesThePersonOfTheIdentity() {
        final Map<String, Object> person = Map.of("firstName", "Amy");

        assertThat(initialize(Map.of(), Map.of(SecurityIdentityConstant.PERSON_ID, PERSON_ID,
                SecurityIdentityConstant.PERSON, person))).isTrue();

        assertThat(user.getPersonId()).isEqualTo(PERSON_ID);
        assertThat(user.getCreator()).isEqualTo(PERSON_ID);
        assertThat(user.getPersonData()).isEqualTo(person);
    }

    @Test
    void leavesThePersonEmptyIfTheIdentityHasNone() {
        assertThat(initialize(Map.of(), Map.of())).isFalse();

        assertThat(user.getPersonId()).isNull();
        assertThat(user.getPersonData()).isNull();
    }

    @Test
    void takesTheLoginDataOfTheToken() {
        assertThat(initialize(Map.of("jti", "1", "raw_token", "raw", "email", "amy@example.test",
                "preferred_username", "amy"), Map.of())).isFalse();

        assertThat(user.getRawToken()).isEqualTo("raw");
        assertThat(user.getEmail()).isEqualTo("amy@example.test");
        assertThat(user.getPreferredUsername()).isEqualTo("amy");
        assertThat(user.getPersonId()).isNull();
    }
}
