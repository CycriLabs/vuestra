package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.CalendarFeedsService;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

/**
 * Deletes the calendar feed of the current person, if any.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskRevokeCalendarFeed extends ServiceTask {
    private final CalendarFeedsService calendarFeedsService;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        if (generalVariableAccessor.isValidateOnly()) {
            requirePerson(authenticatedUser);
        } else {
            calendarFeedsService.revokeCalendarFeed();
        }
    }

    /**
     * A calendar feed belongs to a person, so the login has to be connected to one.
     */
    static void requirePerson(final AuthenticatedUser user) {
        final String personId = user.getPersonId();
        if (personId == null || personId.isBlank()) {
            throw new ProcessValidationError("No person is connected to the login.");
        }
    }
}
