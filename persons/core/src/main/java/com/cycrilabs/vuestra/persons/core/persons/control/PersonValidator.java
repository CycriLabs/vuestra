package com.cycrilabs.vuestra.persons.core.persons.control;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.InvalidPersonException;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

/**
 * Domain rules of persons: only natural persons are created as such. Organizations are created
 * with their owner by the organizations service.
 */
public final class PersonValidator {
    private PersonValidator() {
    }

    public static void validateCreate(@NotNull final CreatePersonDTO dto) {
        if (dto.getPersonType() != PersonType.NATURAL) {
            throw new InvalidPersonException("Only natural persons can be created.");
        }
    }
}
