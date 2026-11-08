package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.ColleaguesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Marks a colleague as favourite of the current person and returns the favourite.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskAddFavouriteColleague extends ServiceTask {
    private final ColleaguesService colleaguesService;
    private final RequestExecutionContext requestExecutionContext;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID colleagueId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        if (validateOnly) {
            TaskRevokeCalendarFeed.requirePerson(authenticatedUser);
        }
        requestExecutionContext.setValidateOnly(validateOnly);
        final FavouriteColleagueDTO favourite = FloorPlanTaskErrors.reportAsValidationError(
                validateOnly, () -> colleaguesService.addFavourite(colleagueId));
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(favourite);
        }
    }
}
