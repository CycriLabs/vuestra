package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.ColleaguesService;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

/**
 * Removes a colleague from the favourites of the current person, if present.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskRemoveFavouriteColleague extends ServiceTask {
    private final ColleaguesService colleaguesService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        if (generalVariableAccessor.isValidateOnly()) {
            TaskRevokeCalendarFeed.requirePerson(authenticatedUser);
        } else {
            colleaguesService.removeFavourite(getVariable(ProcessConstants.ENTITY_ID, UUID.class));
        }
    }
}
