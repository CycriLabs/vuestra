package com.cycrilabs.vuestra.persons.web.persons.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.persons.client.rest.persons.boundary.PersonsResource;
import com.cycrilabs.vuestra.persons.client.rest.persons.entity.PersonsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class PersonsResourceImpl implements PersonsResource {
    private final PersonsService personsController;

    @Override
    public PersonDTO create(final CreatePersonDTO dto, final ExecutionParamDTO executionParams) {
        try {
            return personsController.create(dto);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public ListDTO<PersonDTO> read(final PersonsRequestParamDTO queryParams) {
        return personsController.read(PersonsRequestDTO.builder()
                .personsIds(queryParams.getPersonsIds())
                .top(queryParams.getTop())
                .skip(queryParams.getSkip())
                .sort(queryParams.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public PersonDTO read(final UUID id) {
        try {
            return personsController.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public PersonDTO readByEmail(final String email) {
        try {
            return personsController.readByEmail(email);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
