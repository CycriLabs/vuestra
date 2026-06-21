package com.cycrilabs.vuestra.persons.api.persons.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface PersonsService {
    PersonDTO create(CreatePersonDTO dto) throws DuplicateEntityKeyException;

    ListDTO<PersonDTO> read(PersonsRequestDTO request);

    PersonDTO read(UUID id) throws DataNotFoundException;

    PersonDTO readByEmail(String email) throws DataNotFoundException;
}
