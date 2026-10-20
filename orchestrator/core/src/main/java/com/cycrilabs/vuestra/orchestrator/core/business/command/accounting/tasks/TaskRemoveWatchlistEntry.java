package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskRemoveWatchlistEntry extends ServiceTask {
    private final WatchlistService watchlistService;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID securityId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        if (validateOnly) {
            final boolean watched = watchlistService.read().getData().stream()
                    .anyMatch(entry -> securityId.equals(entry.getSecurityId()));
            if (!watched) {
                throw new ProcessValidationError(MessageFormat.format(
                        "The security with given ID \"{0}\" is not on the watchlist",
                        securityId));
            }
            return;
        }

        try {
            watchlistService.remove(securityId);
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
