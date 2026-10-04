package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateSecurity extends ServiceTask {
    private final SecuritiesService securitiesService;

    @Override
    protected void execute() {
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateSecurityDTO payload =
                generalVariableAccessor.getPayload(UpdateSecurityDTO.class);

        try {
            if (generalVariableAccessor.isValidateOnly()) {
                final List<APIErrorDetailDTO> validationResult =
                        beanValidationService.validate(payload);
                if (!validationResult.isEmpty()) {
                    throw new ProcessValidationError(validationResult);
                }
                securitiesService.read(id);
            } else {
                securitiesService.update(id, payload);
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
