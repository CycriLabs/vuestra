package com.cycrilabs.vuestra.orchestrator.web.business.command.persons.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.persons.boundary.PersonsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.persons.boundary.PersonsCommandResource;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;

@RequiredArgsConstructor
@RequestScoped
public class PersonsCommandResourceImpl implements PersonsCommandResource {
    private final PersonsCommandService service;

    @Override
    public ProcessResponseDTO<PersonDTO> create(final ProcessRequestDTO<CreatePersonDTO> request) {
        return service.create(request);
    }
}
