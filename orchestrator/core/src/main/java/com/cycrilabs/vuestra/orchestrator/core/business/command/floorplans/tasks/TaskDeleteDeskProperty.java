package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.FloorPlanProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskPropertiesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteDeskProperty extends ServiceTask {
    private final DeskPropertiesService deskPropertiesService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID organizationId =
                getVariable(FloorPlanProcessConstants.ORGANIZATION_ID, UUID.class);
        final PropertyEntityType entityType = FloorPlanProcessConstants.propertyEntityType(
                getVariable(FloorPlanProcessConstants.DESK_TYPE, String.class));
        final String key = getVariable(FloorPlanProcessConstants.PROPERTY_KEY, String.class);

        // the process reports only errors of the validating task to the caller, so the rules are
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        FloorPlanTaskErrors.reportAsValidationError(validateOnly, () -> {
            deskPropertiesService.delete(organizationId, entityType, key);
            return null;
        });
    }
}
