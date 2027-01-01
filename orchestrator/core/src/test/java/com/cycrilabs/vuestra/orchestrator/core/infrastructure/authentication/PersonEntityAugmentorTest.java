package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionsService;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.ConnectLoginDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;

class PersonEntityAugmentorTest {
    private static final UUID PERSON_ID = UUID.randomUUID();

    private static SecurityIdentity identity(final Principal principal) {
        return QuarkusSecurityIdentity.builder().setPrincipal(principal).build();
    }

    private static SecurityIdentity token(final Map<String, Object> claims) {
        return identity(new Token(claims));
    }

    private static PersonEntityAugmentor augmentor(final PersonsService personsService) {
        return new PersonEntityAugmentor(personsService, new FakePermissionsService());
    }

    private static PersonDTO person() {
        final PersonDTO person = new PersonDTO();
        person.setId(PERSON_ID);
        return person;
    }

    @Test
    void connectsTheLoginOfATokenWithEmail() {
        final FakePersonsService personsService = new FakePersonsService(0);

        final SecurityIdentity identity = augmentor(personsService).augment(
                token(Map.of("email", "alice@example.com", "given_name", "Alice",
                        "family_name", "Doe")));

        assertThat(identity.<Object>getAttribute(SecurityIdentityConstant.PERSON_ID))
                .isEqualTo(PERSON_ID);
        assertThat(personsService.logins).singleElement().satisfies(login -> {
            assertThat(login.getEmail()).isEqualTo("alice@example.com");
            assertThat(login.getFirstName()).isEqualTo("Alice");
            assertThat(login.getLastName()).isEqualTo("Doe");
        });
    }

    @Test
    void addsThePermissionsOfThePersonAsRoles() {
        final FakePermissionsService permissionsService =
                new FakePermissionsService("projects.create", "issues.create");

        final SecurityIdentity identity =
                new PersonEntityAugmentor(new FakePersonsService(0), permissionsService)
                        .augment(token(Map.of("email", "alice@example.com")));

        assertThat(identity.getRoles()).containsExactlyInAnyOrder("projects.create",
                "issues.create");
        assertThat(permissionsService.requests)
                .containsExactly(Map.entry(PERSON_ID, "alice@example.com"));
    }

    @Test
    void keepsThePersonIfThePermissionsCannotBeResolved() {
        final PersonEntityAugmentor augmentor =
                new PersonEntityAugmentor(new FakePersonsService(0),
                        new FailingPermissionsService());

        final SecurityIdentity identity =
                augmentor.augment(token(Map.of("email", "alice@example.com")));

        assertThat(identity.<Object>getAttribute(SecurityIdentityConstant.PERSON_ID))
                .isEqualTo(PERSON_ID);
        assertThat(identity.getRoles()).isEmpty();
    }

    @Test
    void retriesWhenAConcurrentRequestCreatedThePerson() {
        final FakePersonsService personsService = new FakePersonsService(1);

        final SecurityIdentity identity = augmentor(personsService).augment(
                token(Map.of("email", "alice@example.com")));

        assertThat(identity.<Object>getAttribute(SecurityIdentityConstant.PERSON_ID))
                .isEqualTo(PERSON_ID);
        assertThat(personsService.logins).hasSize(2);
    }

    @Test
    void continuesWithoutPersonIfTheLoginCannotBeConnected() {
        final FakePersonsService personsService = new FakePersonsService(2);

        final SecurityIdentity identity = augmentor(personsService).augment(
                token(Map.of("email", "office@example.com")));

        assertThat(identity.getAttributes()).doesNotContainKey(SecurityIdentityConstant.PERSON_ID);
    }

    @Test
    void readsPersonsOfTokensWithoutEmailByPrincipalName() {
        final FakePersonsService personsService = new FakePersonsService(0);

        final SecurityIdentity identity = augmentor(personsService)
                .augment(identity(() -> "service-account"));

        assertThat(identity.getAttributes()).doesNotContainKey(SecurityIdentityConstant.PERSON_ID);
        assertThat(personsService.logins).isEmpty();
        assertThat(personsService.readEmails).containsExactly("service-account");
    }

    @Test
    void fallsBackToTheLocalPartOfTheEmailWithoutGivenName() {
        final ConnectLoginDTO login = PersonEntityAugmentor.toLogin(
                token(Map.of("email", "alice@example.com", "given_name", " ")));

        assertThat(login.getFirstName()).isEqualTo("alice");
        assertThat(login.getLastName()).isNull();
    }

    @Test
    void ignoresTokensWithoutEmail() {
        assertThat(PersonEntityAugmentor.toLogin(token(Map.of("given_name", "Alice")))).isNull();
        assertThat(PersonEntityAugmentor.toLogin(identity(() -> "alice"))).isNull();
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

    private static final class FakePermissionsService implements PermissionsService {
        private final Set<String> permissions;
        private final List<Map.Entry<UUID, String>> requests = new ArrayList<>();

        private FakePermissionsService(final String... permissions) {
            this.permissions = Set.of(permissions);
        }

        @Override
        public Set<String> resolve(final UUID personId, final String email) {
            requests.add(Map.entry(personId, email));
            return permissions;
        }

        @Override
        public List<PermissionDefinition> catalog() {
            throw new UnsupportedOperationException();
        }
    }

    private static final class FailingPermissionsService implements PermissionsService {
        @Override
        public Set<String> resolve(final UUID personId, final String email) {
            throw new IllegalStateException("database unavailable");
        }

        @Override
        public List<PermissionDefinition> catalog() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Fails {@link #connectLogin} with a duplicate as often as configured.
     */
    private static final class FakePersonsService implements PersonsService {
        private final List<ConnectLoginDTO> logins = new ArrayList<>();
        private final List<String> readEmails = new ArrayList<>();
        private int duplicates;

        private FakePersonsService(final int duplicates) {
            this.duplicates = duplicates;
        }

        @Override
        public PersonDTO connectLogin(final ConnectLoginDTO login)
                throws DuplicateEntityKeyException {
            logins.add(login);
            if (duplicates > 0) {
                duplicates--;
                throw new DuplicateEntityKeyException("duplicate");
            }
            return person();
        }

        @Override
        public List<PersonDTO> readColleagues(final String search, final int limit) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<UUID> readColleagueIds(final Set<UUID> personIds) {
            throw new UnsupportedOperationException();
        }

        @Override
        public PersonDTO readByEmail(final String email) throws DataNotFoundException {
            readEmails.add(email);
            throw new DataNotFoundException("not found");
        }

        @Override
        public PersonDTO create(final CreatePersonDTO dto) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ListDTO<PersonDTO> read(final PersonsRequestDTO request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public PersonDTO read(final UUID id) {
            throw new UnsupportedOperationException();
        }
    }
}
