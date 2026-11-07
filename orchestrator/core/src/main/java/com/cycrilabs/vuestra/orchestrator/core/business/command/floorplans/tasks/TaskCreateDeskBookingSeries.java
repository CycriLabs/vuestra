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
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateDeskBookingSeries extends ServiceTask {
    private final DeskBookingSeriesService deskBookingSeriesService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID organizationId =
                getVariable(FloorPlanProcessConstants.ORGANIZATION_ID, UUID.class);
        final CreateDeskBookingSeriesDTO payload =
                generalVariableAccessor.getPayload(CreateDeskBookingSeriesDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
        }

        // like booking a single desk, the executing task checks the rules again under a lock
        requestExecutionContext.setValidateOnly(validateOnly);

        final DeskBookingSeriesDTO series =
                FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
                    final DeskBookingSeriesDTO created =
                            deskBookingSeriesService.createSeries(organizationId, payload);
                    if (!validateOnly) {
                        deskBookingNotifications.seriesCreated(created);
                    }
                    return created;
                });
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(series);
        }
    }
}
