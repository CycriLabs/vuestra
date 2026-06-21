package com.cycrilabs.vuestra.orchestrator.core.business.query.persons.boundary;

import java.util.UUID;
import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary.PersonsQueryService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestScoped
public class PersonsQueryServiceImpl implements PersonsQueryService {
    private final PersonsService service;

    @Override
    public PersonDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }

    @Override
    public ListDTO<PersonDTO> read(final PersonsRequestDTO requestParams) {
        return service.read(requestParams);
    }
}
