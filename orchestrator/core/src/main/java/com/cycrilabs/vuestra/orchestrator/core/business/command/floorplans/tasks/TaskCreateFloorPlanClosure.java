package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateFloorPlanClosure extends ServiceTask {
    private final FloorPlansService floorPlansService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID floorPlanId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final CreateFloorPlanClosureDTO payload =
                generalVariableAccessor.getPayload(CreateFloorPlanClosureDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        // the process reports only errors of the validating task to the caller, so the rules are
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        final FloorPlanClosureDTO closure = FloorPlanTaskErrors.reportAsValidationError(
                validateOnly, () -> floorPlansService.createClosure(floorPlanId, payload));
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(closure);
        }
    }
}
