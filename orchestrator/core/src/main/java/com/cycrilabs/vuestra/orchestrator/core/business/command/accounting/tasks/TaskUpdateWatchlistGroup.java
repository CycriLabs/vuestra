package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateWatchlistGroup extends ServiceTask {
    private final WatchlistGroupsService watchlistGroupsService;

    @Override
    protected void execute() {
        final UUID groupId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateWatchlistGroupDTO payload =
                generalVariableAccessor.getPayload(UpdateWatchlistGroupDTO.class);
        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        // a duplicate name is passed on to be answered with 409 by the resource
        try {
            generalVariableAccessor.setProcessResult(
                    watchlistGroupsService.update(groupId, payload));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
