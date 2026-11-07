package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control.OrganizationProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.TeamsService;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskRemoveTeamMember extends ServiceTask {
    private final TeamsService teamsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID organizationId =
                getVariable(OrganizationProcessConstants.ORGANIZATION_ID, UUID.class);
        final UUID teamId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UUID employmentId =
                getVariable(OrganizationProcessConstants.EMPLOYMENT_ID, UUID.class);

        // the process reports only errors of the validating task to the caller, so the rules are
        // also checked by the service there
        requestExecutionContext.setValidateOnly(validateOnly);

        OrganizationTaskErrors.reportAsValidationError(() -> {
            teamsService.removeMember(organizationId, teamId, employmentId);
            return null;
        });
    }
}
