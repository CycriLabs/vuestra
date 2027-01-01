package com.cycrilabs.vuestra.orchestrator.core.business.query.persons.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.BadRequestException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

class PersonSummariesTest {
    private static final UUID CAROL = UUID.randomUUID();
    private static final UUID SOMEBODY = UUID.randomUUID();

    @Test
    void returnsTheNameOfAPerson() {
        assertThat(PersonSummaries.toSummary(carol(), SOMEBODY.toString(), Set.of(SOMEBODY)))
                .isEqualTo(new PersonSummaryDTO(CAROL, "Carol", "Jones", null));
    }

    @Test
    void returnsTheEmailOfAColleague() {
        assertThat(PersonSummaries.toSummary(carol(), SOMEBODY.toString(), Set.of(CAROL)))
                .isEqualTo(new PersonSummaryDTO(CAROL, "Carol", "Jones", "carol@example.com"));
    }

    @Test
    void returnsTheOwnEmail() {
        assertThat(PersonSummaries.toSummary(carol(), CAROL.toString(), Set.of()).email())
                .isEqualTo("carol@example.com");
    }

    @Test
    void returnsTheNameForALoginWithoutPerson() {
        assertThat(PersonSummaries.toSummary(carol(), null, Set.of()))
                .isEqualTo(new PersonSummaryDTO(CAROL, "Carol", "Jones", null));
    }

    @Test
    void sortsByName() {
        assertThatCode(() -> PersonSummaries.validateSort(
                List.of(sort("lastName"), sort("firstName")))).doesNotThrowAnyException();
    }

    @Test
    void sortsByNameWithoutRequestedOrder() {
        assertThatCode(() -> PersonSummaries.validateSort(null)).doesNotThrowAnyException();
        assertThatCode(() -> PersonSummaries.validateSort(List.of())).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "email", "created", "address.city", "LASTNAME" })
    void sortsOnlyByName(final String field) {
        assertThatThrownBy(() -> PersonSummaries.validateSort(
                List.of(sort("lastName"), sort(field))))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("firstName and lastName");
    }

    private static SortRequestDTO sort(final String field) {
        return new SortRequestDTO(field, SortOrder.ASC);
    }

    private static PersonDTO carol() {
        final PersonDTO person = new PersonDTO();
        person.setId(CAROL);
        person.setFirstName("Carol");
        person.setLastName("Jones");
        person.setEmail("carol@example.com");
        return person;
    }
}
