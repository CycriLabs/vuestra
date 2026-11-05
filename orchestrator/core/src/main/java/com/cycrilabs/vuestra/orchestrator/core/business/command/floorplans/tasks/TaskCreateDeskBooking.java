package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.FloorPlanProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateDeskBooking extends ServiceTask {
    private final FloorPlansService floorPlansService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID organizationId =
                getVariable(FloorPlanProcessConstants.ORGANIZATION_ID, UUID.class);
        final CreateDeskBookingDTO payload =
                generalVariableAccessor.getPayload(CreateDeskBookingDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        // the process reports only errors of the validating task to the caller, so the rules are
        // also checked by the service there; the executing task checks them again under a lock
        requestExecutionContext.setValidateOnly(validateOnly);

        final DeskBookingDTO booking =
                FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
                    final DeskBookingDTO created =
                            floorPlansService.createBooking(organizationId, payload);
                    if (!validateOnly) {
                        deskBookingNotifications.bookingCreated(created);
                    }
                    return created;
                });
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(booking);
        }
    }
}
