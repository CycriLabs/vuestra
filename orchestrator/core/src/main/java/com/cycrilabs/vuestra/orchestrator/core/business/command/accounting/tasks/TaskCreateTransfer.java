package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.boundary.TransfersService;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateTransfer extends ServiceTask {
    private final TransfersService transfersService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final TransferTransactionDTO payload =
                generalVariableAccessor.getPayload(TransferTransactionDTO.class);
        payload.setCreator(generalVariableAccessor.getCreator());

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        if (!validateOnly) {
            try {
                final TransferDTO transfer = transfersService.create(payload);
                generalVariableAccessor.setProcessResult(transfer);
            } catch (final DataNotFoundException | InvalidTransferException
                           | InvalidTransactionException e) {
                throw new ProcessValidationError(e.getMessage());
            }
        }
    }
}
