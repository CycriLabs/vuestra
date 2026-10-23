package com.cycrilabs.vuestra.persons.core.organizations.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

class EmploymentValidatorTest {
    private static Person person(final PersonType personType) {
        final Person person = new Person();
        person.setId(UUID.randomUUID());
        person.setPersonType(personType);
        return person;
    }

    private static Employment employment(final Person organization, final Person employee,
            final LocalDate startDate, final LocalDate endDate) {
        final Employment employment = new Employment();
        employment.setOrganization(organization);
        employment.setPerson(employee);
        employment.setStartDate(startDate);
        employment.setEndDate(endDate);
        return employment;
    }

    @Test
    void acceptsANaturalPersonEmployedByAJuristicPerson() {
        final Employment employment = employment(person(PersonType.JURISTIC),
                person(PersonType.NATURAL), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

        assertThatCode(() -> EmploymentValidator.validate(employment))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsNaturalPersonsAsOrganization() {
        final Employment employment = employment(person(PersonType.NATURAL),
                person(PersonType.NATURAL), null, null);

        assertThatThrownBy(() -> EmploymentValidator.validate(employment))
                .isInstanceOf(InvalidEmploymentException.class)
                .hasMessageContaining("is not an organization");
    }

    @Test
    void rejectsJuristicPersonsAsEmployee() {
        final Employment employment = employment(person(PersonType.JURISTIC),
                person(PersonType.JURISTIC), null, null);

        assertThatThrownBy(() -> EmploymentValidator.validate(employment))
                .isInstanceOf(InvalidEmploymentException.class)
                .hasMessageContaining("cannot be employed");
    }

    @Test
    void acceptsMissingOrEqualDates() {
        final LocalDate date = LocalDate.of(2026, 3, 1);

        assertThatCode(() -> EmploymentValidator.validateDates(null, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> EmploymentValidator.validateDates(date, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> EmploymentValidator.validateDates(null, date))
                .doesNotThrowAnyException();
        assertThatCode(() -> EmploymentValidator.validateDates(date, date))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsEndDatesBeforeTheStartDate() {
        assertThatThrownBy(() -> EmploymentValidator.validateDates(LocalDate.of(2026, 3, 2),
                LocalDate.of(2026, 3, 1)))
                .isInstanceOf(InvalidEmploymentException.class)
                .hasMessageContaining("is before start date");
    }
}
