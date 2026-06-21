package com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface PersonsQueryService {
    PersonDTO read(final @NotNull UUID id) throws DataNotFoundException;

    ListDTO<PersonDTO> read(@Valid final PersonsRequestDTO requestParams);
}
