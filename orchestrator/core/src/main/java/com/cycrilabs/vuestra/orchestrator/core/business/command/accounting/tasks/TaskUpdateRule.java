package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.boundary.RulesService;
import com.cycrilabs.vuestra.accounting.api.rules.entity.InvalidRuleException;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateRule extends ServiceTask {
    private final RulesService rulesService;

    @Override
    protected void execute() {
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final SaveRuleDTO payload = generalVariableAccessor.getPayload(SaveRuleDTO.class);

        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        try {
            final RuleDTO rule = rulesService.update(id, payload);
            generalVariableAccessor.setProcessResult(rule);
        } catch (final InvalidRuleException | DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
