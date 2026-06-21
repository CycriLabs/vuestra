package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.milestones.boundary.MilestonesService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteMilestone extends ServiceTask {
    private final MilestonesService milestonesService;;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID milestoneId =
                getVariable(SharedProcessConstants.BUSINESS_IDENTIFIER, UUID.class);

        if (validateOnly) {
            // Just to validate existence
            final MilestoneDTO milestone = milestonesService.read(milestoneId);
            assert milestone != null;
        }

        if (!validateOnly) {
            try  {
                milestonesService.delete(milestoneId);
                // TODO: Adapt results
                setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(Response.Status.OK.getStatusCode()));
            } catch (final Exception e) {
                setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
            }
        }
    }
}
