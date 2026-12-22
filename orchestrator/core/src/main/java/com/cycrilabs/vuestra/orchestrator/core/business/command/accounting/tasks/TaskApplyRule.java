package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.boundary.RulesService;
import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.CurrentAccessContext;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskApplyRule extends ServiceTask {
    private final RulesService rulesService;
    private final CurrentAccessContext currentAccessContext;

    @Override
    protected void execute() {
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final ApplyRuleDTO payload = generalVariableAccessor.getPayload(ApplyRuleDTO.class);

        try {
            if (generalVariableAccessor.isValidateOnly()) {
                rulesService.read(id);
            } else {
                final RuleApplicationResultDTO result = rulesService.apply(id, payload,
                        currentAccessContext.get());
                generalVariableAccessor.setProcessResult(result);
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
