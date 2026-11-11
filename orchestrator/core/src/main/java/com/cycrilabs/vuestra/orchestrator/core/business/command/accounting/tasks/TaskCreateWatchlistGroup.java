package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateWatchlistGroup extends ServiceTask {
    private final WatchlistGroupsService watchlistGroupsService;

    @Override
    protected void execute() {
        final CreateWatchlistGroupDTO payload =
                generalVariableAccessor.getPayload(CreateWatchlistGroupDTO.class);
        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        // a duplicate name is passed on to be answered with 409 by the resource
        generalVariableAccessor.setProcessResult(watchlistGroupsService.create(payload));
    }
}
