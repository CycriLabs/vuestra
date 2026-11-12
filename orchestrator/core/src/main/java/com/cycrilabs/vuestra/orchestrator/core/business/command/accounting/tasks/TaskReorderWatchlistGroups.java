package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskReorderWatchlistGroups extends ServiceTask {
    private final WatchlistGroupsService watchlistGroupsService;

    @Override
    protected void execute() {
        final ReorderWatchlistGroupsDTO payload =
                generalVariableAccessor.getPayload(ReorderWatchlistGroupsDTO.class);
        if (generalVariableAccessor.isValidateOnly()) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        // an order that does not contain each group exactly once is passed on to be answered
        // with 400 by the resource
        generalVariableAccessor.setProcessResult(watchlistGroupsService.reorder(payload));
    }
}
