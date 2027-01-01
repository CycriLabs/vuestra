package com.cycrilabs.vuestra.orchestrator.core.business.command.persons.boundary;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.persons.boundary.PersonsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.persons.control.CreatePersonProcess;
import com.cycrilabs.vuestra.persons.api.permissions.PersonsPermissions;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;

@RequiredArgsConstructor
@RequestScoped
public class PersonsCommandServiceImpl implements PersonsCommandService {
    private final ProcessStarter processStarter;

    @RolesAllowed(PersonsPermissions.PERSONS_CREATE)
    @Override
    public ProcessResponseDTO<PersonDTO> create(final ProcessRequestDTO<CreatePersonDTO> request) {
        return processStarter.startProcess(CreatePersonProcess.class, request);
    }
}
