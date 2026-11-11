package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteWatchlistGroup extends ServiceTask {
    private final WatchlistGroupsService watchlistGroupsService;

    @Override
    protected void execute() {
        final UUID groupId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        try {
            if (generalVariableAccessor.isValidateOnly()) {
                watchlistGroupsService.read(groupId);
            } else {
                watchlistGroupsService.delete(groupId);
            }
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
