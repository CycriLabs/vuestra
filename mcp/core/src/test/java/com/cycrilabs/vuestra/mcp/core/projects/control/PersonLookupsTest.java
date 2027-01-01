package com.cycrilabs.vuestra.mcp.core.projects.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary.PersonsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkiverse.mcp.server.ToolCallException;

class PersonLookupsTest {
    private static final PersonSummaryDTO CAROL = person("Carol", "Jones");
    private static final PersonSummaryDTO CAROLINE = person("Caroline", "Jones");
    private static final PersonSummaryDTO NAMELESS = person(" ", null);

    @Test
    void findsAPersonByName() {
        assertThat(lookups(List.of(CAROL, CAROLINE)).resolve(" carol jones "))
                .isEqualTo(CAROL.id().toString());
    }

    @Test
    void listsTheNamesIfSeveralPersonsMatch() {
        assertThatThrownBy(() -> lookups(List.of(CAROL, CAROLINE)).resolve("carol"))
                .isInstanceOf(ToolCallException.class)
                .hasMessageContaining("Carol Jones, Caroline Jones");
    }

    @Test
    void asksForNameOrEmailIfNobodyMatches() {
        assertThatThrownBy(() -> lookups(List.of()).resolve("Dave"))
                .isInstanceOf(ToolCallException.class)
                .hasMessage("Unknown assignee 'Dave'. Pass the name or the complete email of a "
                        + "person.");
    }

    @Test
    void findsAPersonByTheCompleteEmail() {
        final PrincipalDTO organization = principal(PrincipalType.ORGANIZATION, "c@example.com");
        final PrincipalDTO similar = principal(PrincipalType.PERSON, "cc@example.com");
        final PrincipalDTO person = principal(PrincipalType.PERSON, "C@example.com");

        assertThat(lookups(List.of(), organization, similar, person).resolve("c@example.com"))
                .isEqualTo(person.getId().toString());
    }

    @Test
    void findsTheCallingUser() {
        assertThat(lookups(List.of()).resolve("Me")).isEqualTo("the-user");
    }

    @Test
    void namesPersonsByNameAndOthersById() {
        final String unknown = UUID.randomUUID().toString();

        assertThat(List.of(CAROL.id().toString(), NAMELESS.id().toString(), unknown, "no-id"))
                .extracting(lookups(List.of(CAROL, NAMELESS)).names())
                .containsExactly("Carol Jones", NAMELESS.id().toString(), unknown, "no-id");
    }

    private static PersonLookups lookups(final List<PersonSummaryDTO> persons,
            final PrincipalDTO... principals) {
        final AuthenticatedUser user = new AuthenticatedUser();
        user.setPersonId("the-user");
        return new PersonLookups(new Persons(persons),
                search -> new ListDTO<>(List.of(principals), Long.valueOf(principals.length)),
                user);
    }

    private static PersonSummaryDTO person(final String firstName, final String lastName) {
        return new PersonSummaryDTO(UUID.randomUUID(), firstName, lastName, "p@example.com");
    }

    private static PrincipalDTO principal(final PrincipalType type, final String email) {
        return new PrincipalDTO(type, UUID.randomUUID(), "Name", email, false);
    }

    private record Persons(List<PersonSummaryDTO> persons) implements PersonsQueryService {
        @Override
        public PersonSummaryDTO read(final UUID id) throws DataNotFoundException {
            return persons.stream()
                    .filter(person -> person.id().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new DataNotFoundException("not found"));
        }

        @Override
        public ListDTO<PersonSummaryDTO> read(final PersonsRequestDTO request) {
            return new ListDTO<>(persons, Long.valueOf(persons.size()));
        }
    }
}
