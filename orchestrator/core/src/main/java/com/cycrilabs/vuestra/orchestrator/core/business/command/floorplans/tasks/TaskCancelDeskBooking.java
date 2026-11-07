package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCancelDeskBooking extends ServiceTask {
    private final FloorPlansService floorPlansService;
    private final DeskBookingSeriesService deskBookingSeriesService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final RequestExecutionContext requestExecutionContext;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        // the process reports only errors of the validating task to the caller, so the rules are
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
            // read before deleting, the notification describes the cancelled booking
            final DeskBookingDTO booking = validateOnly ? null : floorPlansService.readBooking(id);
            floorPlansService.deleteBooking(id);
            if (!validateOnly) {
                // the calendar event of an occurrence is its series without the cancelled date
                deskBookingNotifications.bookingCancelled(booking,
                        DeskBookingNotifications.personId(authenticatedUser),
                        booking.getSeriesId() == null ? null
                                : deskBookingSeriesService.readSeries(booking.getSeriesId()));
            }
            return null;
        });
    }
}
