package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskAddWatchlistEntry extends ServiceTask {
    private final WatchlistService watchlistService;
    private final SecuritiesService securitiesService;
    private final WatchlistGroupsService watchlistGroupsService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final AddWatchlistEntryDTO payload =
                generalVariableAccessor.getPayload(AddWatchlistEntryDTO.class);

        try {
            if (validateOnly) {
                final List<APIErrorDetailDTO> validationResult =
                        beanValidationService.validate(payload);
                if (!validationResult.isEmpty()) {
                    throw new ProcessValidationError(validationResult);
                }
                securitiesService.read(payload.getSecurityId());
                WatchlistTaskValidations.requireGroups(watchlistGroupsService,
                        payload.getGroupIds());
            } else {
                generalVariableAccessor.setProcessResult(watchlistService.add(payload));
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
