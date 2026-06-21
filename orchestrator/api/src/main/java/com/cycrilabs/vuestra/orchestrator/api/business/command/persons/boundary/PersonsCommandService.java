package com.cycrilabs.vuestra.orchestrator.api.business.command.persons.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;

public interface PersonsCommandService {
    ProcessResponseDTO<PersonDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreatePersonDTO> request);
}
