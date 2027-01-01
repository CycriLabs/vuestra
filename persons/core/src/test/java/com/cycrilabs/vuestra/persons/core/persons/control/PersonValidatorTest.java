package com.cycrilabs.vuestra.persons.core.persons.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.InvalidPersonException;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

class PersonValidatorTest {
    private static CreatePersonDTO person(final PersonType personType) {
        final CreatePersonDTO dto = new CreatePersonDTO();
        dto.setPersonType(personType);
        dto.setFirstName("Jane");
        dto.setEmail("jane@example.com");
        return dto;
    }

    @Test
    void createsNaturalPersons() {
        assertThatCode(() -> PersonValidator.validateCreate(person(PersonType.NATURAL)))
                .doesNotThrowAnyException();
    }

    @Test
    void createsNaturalPersonsOnly() {
        assertThatThrownBy(() -> PersonValidator.validateCreate(person(PersonType.JURISTIC)))
                .isInstanceOf(InvalidPersonException.class)
                .hasMessage("Only natural persons can be created.");
    }

    @Test
    void requiresAType() {
        assertThatThrownBy(() -> PersonValidator.validateCreate(person(null)))
                .isInstanceOf(InvalidPersonException.class);
    }
}
