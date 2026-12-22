package com.cycrilabs.vuestra.orchestrator.core.infrastructure.access;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AclEntryDTO;
import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

class PrincipalsTest {
    private static final Principal ALICE = Principal.person(UUID.randomUUID());
    private static final Principal BOB = Principal.person(UUID.randomUUID());
    private static final Principal ACME = Principal.organization(UUID.randomUUID());
    private static final Principal DELETED = Principal.person(UUID.randomUUID());

    @Test
    void namesOwnerAndEntriesAndSortsTheEntries() {
        final AccessDTO access = access(ALICE, DELETED, BOB, ACME);

        final AccessDTO resolved = Principals.resolve(access, Map.of(
                ALICE, named(ALICE, "Alice Doe"),
                BOB, named(BOB, "bob Doe"),
                ACME, named(ACME, "Acme")));

        assertThat(resolved.getOwner().getName()).isEqualTo("Alice Doe");
        assertThat(resolved.getMyPermission()).isEqualTo(Permission.MANAGE);
        assertThat(resolved.getEntries()).extracting(entry -> entry.getPrincipal().getId())
                .containsExactly(ACME.id(), BOB.id(), DELETED.id());
    }

    @Test
    void marksPrincipalsThatNoLongerExist() {
        final AccessDTO resolved = Principals.resolve(access(DELETED, DELETED), Map.of());

        assertThat(resolved.getOwner().isUnknown()).isTrue();
        assertThat(resolved.getEntries()).singleElement().satisfies(entry -> {
            assertThat(entry.getPrincipal().isUnknown()).isTrue();
            assertThat(entry.getPrincipal().getId()).isEqualTo(DELETED.id());
            assertThat(entry.getPermission()).isEqualTo(Permission.READ);
        });
    }

    @Test
    void entitiesWithoutOwnerStayWithoutOwner() {
        assertThat(Principals.resolve(access(null), Map.of()).getOwner()).isNull();
    }

    @Test
    void juristicPersonsAreOrganizations() {
        final PersonDTO person = new PersonDTO();
        person.setPersonType(PersonType.JURISTIC);
        person.setFirstName("Acme");

        final PrincipalDTO principal = Principals.toPrincipal(person);

        assertThat(principal.getType()).isEqualTo(PrincipalType.ORGANIZATION);
        assertThat(principal.getName()).isEqualTo("Acme");
    }

    private static AccessDTO access(final Principal owner, final Principal... principals) {
        return new AccessDTO(owner == null ? null : PrincipalDTO.unresolved(owner),
                Visibility.PRIVATE,
                List.of(principals).stream()
                        .map(principal -> new AclEntryDTO(PrincipalDTO.unresolved(principal),
                                Permission.READ))
                        .toList(),
                Permission.MANAGE);
    }

    private static PrincipalDTO named(final Principal principal, final String name) {
        return new PrincipalDTO(principal.type(), principal.id(), name, null, false);
    }
}
