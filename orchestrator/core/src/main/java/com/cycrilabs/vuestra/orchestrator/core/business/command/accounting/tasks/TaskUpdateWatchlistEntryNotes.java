package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateWatchlistEntryNotes extends ServiceTask {
    private final WatchlistService watchlistService;

    @Override
    protected void execute() {
        final UUID securityId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateWatchlistEntryNotesDTO payload =
                generalVariableAccessor.getPayload(UpdateWatchlistEntryNotesDTO.class);

        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        try {
            generalVariableAccessor.setProcessResult(
                    watchlistService.updateNotes(securityId, payload));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
