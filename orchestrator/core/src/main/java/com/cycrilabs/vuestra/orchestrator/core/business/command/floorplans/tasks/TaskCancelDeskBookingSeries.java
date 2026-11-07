package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCancelDeskBookingSeries extends ServiceTask {
    private final DeskBookingSeriesService deskBookingSeriesService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final RequestExecutionContext requestExecutionContext;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);

        requestExecutionContext.setValidateOnly(validateOnly);

        FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
            final List<DeskBookingDTO> cancelled = deskBookingSeriesService.deleteSeries(id);
            if (!validateOnly) {
                deskBookingNotifications.seriesCancelled(deskBookingSeriesService.readSeries(id),
                        cancelled, DeskBookingNotifications.personId(authenticatedUser));
            }
            return null;
        });
    }
}
