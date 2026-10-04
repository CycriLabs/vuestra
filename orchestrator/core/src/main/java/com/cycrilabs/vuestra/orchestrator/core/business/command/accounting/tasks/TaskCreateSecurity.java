package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateSecurity extends ServiceTask {
    private final SecuritiesService securitiesService;

    @Override
    protected void execute() {
        final CreateSecurityDTO payload =
                generalVariableAccessor.getPayload(CreateSecurityDTO.class);

        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        try {
            final SecurityDTO security = securitiesService.create(payload);
            generalVariableAccessor.setProcessResult(security);
        } catch (final InvalidInvestmentException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
