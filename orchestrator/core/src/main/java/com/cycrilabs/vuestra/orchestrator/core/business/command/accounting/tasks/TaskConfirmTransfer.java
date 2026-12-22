package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transfers.boundary.TransfersService;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferStatus;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskConfirmTransfer extends ServiceTask {
    private final TransfersService transfersService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final ConfirmTransferDTO payload =
                generalVariableAccessor.getPayload(ConfirmTransferDTO.class);

        try {
            if (validateOnly) {
                final TransferDTO transfer = transfersService.read(id, AccessContext.system());
                if (transfer.getStatus() != TransferStatus.PENDING) {
                    throw new ProcessValidationError(MessageFormat.format(
                            "Transfer with ID \"{0}\" is not pending.", id));
                }
            } else {
                transfersService.confirm(id, payload);
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("Transfer with ID \"{0}\" not found.", id));
        } catch (final InvalidTransferException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
