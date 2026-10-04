package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.boundary.ValuationsService;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.InvalidValuationException;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationKind;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteValuation extends ServiceTask {
    private final ValuationsService valuationsService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        try {
            if (validateOnly) {
                final ValuationDTO valuation = valuationsService.readOne(id);
                if (valuation.getKind() == ValuationKind.OPENING_ANCHOR) {
                    throw new ProcessValidationError(
                            "The opening balance of an account cannot be deleted.");
                }
            } else {
                valuationsService.delete(id);
            }
        } catch (final DataNotFoundException | InvalidValuationException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
