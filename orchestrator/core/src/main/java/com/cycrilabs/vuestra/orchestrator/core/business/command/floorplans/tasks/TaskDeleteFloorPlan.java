package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteFloorPlan extends ServiceTask {
    private final FloorPlansService floorPlansService;
    private final RequestExecutionContext requestExecutionContext;
    private final DeskBookingNotifications deskBookingNotifications;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        // the process reports only errors of the validating task to the caller, so the rules are
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
            final List<DeskBookingDTO> removed = floorPlansService.deleteFloorPlan(id);
            if (!validateOnly) {
                final UUID actorId = DeskBookingNotifications.personId(authenticatedUser);
                for (final DeskBookingDTO booking : removed) {
                    deskBookingNotifications.bookingRemovedWithFloorPlan(booking, actorId);
                }
            }
            return null;
        });
    }
}
