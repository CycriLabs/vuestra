package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.OrganizationProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.EmployeesService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateEmployee extends ServiceTask {
    private final EmployeesService employeesService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID organizationId =
                getVariable(OrganizationProcessConstants.ORGANIZATION_ID, UUID.class);
        final UUID employmentId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateEmploymentDTO payload =
                generalVariableAccessor.getPayload(UpdateEmploymentDTO.class);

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

        final EmployeeDTO employee = OrganizationTaskErrors.reportAsValidationError(
                () -> employeesService.update(organizationId, employmentId, payload));
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(employee);
        }
    }
}
