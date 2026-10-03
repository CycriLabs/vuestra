package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.text.MessageFormat;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.milestones.boundary.MilestonesService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateMilestone extends ServiceTask {
    private final MilestonesService milestonesService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String projectSlug = getVariable(ProjectProcessConstants.PROJECT_SLUG, String.class);
        final CreateMilestoneDTO payload =
                generalVariableAccessor.getPayload(CreateMilestoneDTO.class);
        payload.setCreator(generalVariableAccessor.getCreator());

        requestExecutionContext.setValidateOnly(validateOnly);

        try {
            final MilestoneDTO milestone = milestonesService.create(projectSlug, payload);
            if (!validateOnly) {
                generalVariableAccessor.setProcessResult(milestone);
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("Project \"{0}\" is not existing.", projectSlug));
        }
    }
}
