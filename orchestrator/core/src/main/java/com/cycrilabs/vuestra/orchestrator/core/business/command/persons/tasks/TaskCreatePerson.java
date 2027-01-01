package com.cycrilabs.vuestra.orchestrator.core.business.command.persons.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.InvalidPersonException;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreatePerson extends ServiceTask {
    private final PersonsService personsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final CreatePersonDTO payload = generalVariableAccessor.getPayload(CreatePersonDTO.class);
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();

        requestExecutionContext.setValidateOnly(validateOnly);

        try {
            final PersonDTO person = personsService.create(payload);
            if (!validateOnly) {
                setVariable(ProcessConstants.PROCESS_RESULT, person);
            }
        } catch (final DuplicateEntityKeyException | InvalidPersonException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
