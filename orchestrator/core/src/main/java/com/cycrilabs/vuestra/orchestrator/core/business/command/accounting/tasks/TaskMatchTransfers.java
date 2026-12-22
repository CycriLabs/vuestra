package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transfers.boundary.TransfersService;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.CurrentAccessContext;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskMatchTransfers extends ServiceTask {
    private final TransfersService transfersService;
    private final CurrentAccessContext currentAccessContext;

    @Override
    protected void execute() {
        if (generalVariableAccessor.isValidateOnly()) {
            // nothing to validate; the matching only suggests transfers
            return;
        }

        final MatchTransfersDTO payload =
                generalVariableAccessor.getPayload(MatchTransfersDTO.class);
        final ListDTO<TransferDTO> result = transfersService.match(payload,
                currentAccessContext.get());
        generalVariableAccessor.setProcessResult(result);
    }
}
