package com.cycrilabs.vuestra.orchestrator.web.business.query.persons.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary.PersonsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.persons.boundary.PersonsQueryResource;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.persons.client.rest.persons.entity.PersonsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class PersonsQueryResourceImpl implements PersonsQueryResource {
    private final PersonsQueryService service;

    @Override
    public PersonSummaryDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<PersonSummaryDTO> read(final PersonsRequestParamDTO requestParams) {
        return service.read(ListRequestParamMapper.apply(PersonsRequestDTO.builder(), requestParams)
                .personsIds(requestParams.getPersonsIds())
                .search(requestParams.getSearch())
                .build());
    }
}
