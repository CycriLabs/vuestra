package com.cycrilabs.vuestra.orchestrator.core.business.query.access.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

class PrincipalSearchTest {
    private static final OrganizationDTO ACME = organization("Acme");
    private static final OrganizationDTO GLOBEX = organization("Globex");
    private static final PersonDTO COLLEAGUE = person("Carol", PersonType.NATURAL);
    private static final PersonDTO STRANGER = person("Sam", PersonType.NATURAL);

    @Test
    void organizationsAreFilteredByName() {
        assertThat(PrincipalSearch.combine(" acM ", List.of(ACME, GLOBEX), List.of(COLLEAGUE),
                Optional.empty()))
                .extracting(PrincipalDTO::getName).containsExactly("Acme", "Carol");
    }

    @Test
    void withoutSearchAllOrganizationsAreOffered() {
        assertThat(PrincipalSearch.combine(null, List.of(ACME, GLOBEX), List.of(),
                Optional.empty()))
                .extracting(PrincipalDTO::getName).containsExactly("Acme", "Globex");
    }

    @Test
    void otherPersonsAreFoundByEmail() {
        assertThat(PrincipalSearch.combine("sam@example.com", List.of(ACME), List.of(),
                Optional.of(STRANGER)))
                .extracting(PrincipalDTO::getName).containsExactly("Sam");
    }

    @Test
    void findsThePersonIfAnOrganizationHasTheSameEmail() {
        final OrganizationDTO organization = organization("Umbrella");
        organization.setEmail("sam@example.com");

        assertThat(PrincipalSearch.combine("sam@example.com", List.of(organization), List.of(),
                Optional.of(STRANGER)))
                .extracting(PrincipalDTO::getName).containsExactly("Sam");
    }

    @Test
    void colleaguesFoundByEmailAreOfferedOnce() {
        assertThat(PrincipalSearch.combine("carol@example.com", List.of(), List.of(COLLEAGUE),
                Optional.of(COLLEAGUE)))
                .hasSize(1);
    }

    @Test
    void organizationsAreNotFoundByEmail() {
        assertThat(PrincipalSearch.combine("office@example.com", List.of(), List.of(),
                Optional.of(person("Initech", PersonType.JURISTIC))))
                .isEmpty();
    }

    private static OrganizationDTO organization(final String name) {
        final OrganizationDTO organization = new OrganizationDTO();
        organization.setId(UUID.randomUUID());
        organization.setName(name);
        return organization;
    }

    private static PersonDTO person(final String firstName, final PersonType type) {
        final PersonDTO person = new PersonDTO();
        person.setId(UUID.randomUUID());
        person.setPersonType(type);
        person.setFirstName(firstName);
        return person;
    }
}
