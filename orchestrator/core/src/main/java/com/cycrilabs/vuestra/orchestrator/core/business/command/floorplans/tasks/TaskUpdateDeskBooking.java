package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingChangeDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateDeskBooking extends ServiceTask {
    private final FloorPlansService floorPlansService;
    private final DeskBookingSeriesService deskBookingSeriesService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final RequestExecutionContext requestExecutionContext;
    private final AuthenticatedUser authenticatedUser;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateDeskBookingDTO payload =
                generalVariableAccessor.getPayload(UpdateDeskBookingDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        // like booking a desk, the executing task checks the rules again under a lock
        requestExecutionContext.setValidateOnly(validateOnly);

        final DeskBookingChangeDTO change =
                FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
                    final DeskBookingChangeDTO changed =
                            floorPlansService.updateBooking(id, payload);
                    if (!validateOnly) {
                        final UUID seriesId = changed.before().getSeriesId();
                        deskBookingNotifications.bookingChanged(changed,
                                DeskBookingNotifications.personId(authenticatedUser),
                                seriesId == null ? null
                                        : deskBookingSeriesService.readSeries(seriesId));
                    }
                    return changed;
                });
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(change.after());
        }
    }
}
