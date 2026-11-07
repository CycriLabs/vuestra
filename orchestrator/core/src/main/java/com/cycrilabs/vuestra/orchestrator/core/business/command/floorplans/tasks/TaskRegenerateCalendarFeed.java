package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.CalendarFeedsService;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

/**
 * Creates the calendar feed of the current person, or replaces its token, and returns the feed
 * with its token.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskRegenerateCalendarFeed extends ServiceTask {
    private final CalendarFeedsService calendarFeedsService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        if (generalVariableAccessor.isValidateOnly()) {
            TaskRevokeCalendarFeed.requirePerson(authenticatedUser);
        } else {
            generalVariableAccessor.setProcessResult(
                    calendarFeedsService.regenerateCalendarFeed());
        }
    }
}
