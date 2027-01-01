package com.cycrilabs.vuestra.orchestrator.core.business.query.persons.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary.PersonsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.persons.control.PersonSummaries;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class PersonsQueryServiceImpl implements PersonsQueryService {
    private final PersonSummaries personSummaries;

    @Override
    public PersonSummaryDTO read(final UUID id) throws DataNotFoundException {
        return personSummaries.read(id);
    }

    @Override
    public ListDTO<PersonSummaryDTO> read(final PersonsRequestDTO requestParams) {
        return personSummaries.read(requestParams);
    }
}
