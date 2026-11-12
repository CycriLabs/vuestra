package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateWatchlistEntryGroups extends ServiceTask {
    private final WatchlistService watchlistService;
    private final WatchlistGroupsService watchlistGroupsService;

    @Override
    protected void execute() {
        final UUID securityId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateWatchlistEntryGroupsDTO payload =
                generalVariableAccessor.getPayload(UpdateWatchlistEntryGroupsDTO.class);

        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            WatchlistTaskValidations.requireGroups(watchlistGroupsService, payload.getGroupIds());
            return;
        }

        try {
            generalVariableAccessor.setProcessResult(
                    watchlistService.updateGroups(securityId, payload));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
